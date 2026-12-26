package main

import (
	"crypto/ecdh"
	"crypto/rand"
	"crypto/x509"
	"encoding/base64"
	"encoding/pem"
	"fmt"
	"io"
	"net"
	"net/http"
	"net/http/httptest"
	"net/url"
	"os"
	"os/exec"
	"path/filepath"
	"testing"
	"time"
)

func freePort(t *testing.T) int {
	t.Helper()
	listener, err := net.Listen("tcp4", "127.0.0.1:0")
	if err != nil {
		t.Fatal(err)
	}
	defer listener.Close()
	return listener.Addr().(*net.TCPAddr).Port
}

func TestXHTTP(t *testing.T) {
	t.Run("plain", func(t *testing.T) { testXHTTP(t, "", "", "packet-up") })
	t.Run("tls", func(t *testing.T) {
		fixture := httptest.NewTLSServer(http.NotFoundHandler())
		defer fixture.Close()
		pair := fixture.TLS.Certificates[0]
		data, err := x509.MarshalPKCS8PrivateKey(pair.PrivateKey)
		if err != nil {
			t.Fatal(err)
		}
		cert := pem.EncodeToMemory(&pem.Block{Type: "CERTIFICATE", Bytes: pair.Certificate[0]})
		key := pem.EncodeToMemory(&pem.Block{Type: "PRIVATE KEY", Bytes: data})
		serverTLS := fmt.Sprintf(`"security":"tls","tlsSettings":{"certificates":[{"certificate":[%q],"key":[%q]}]},`, cert, key)
		clientTLS := fmt.Sprintf(`"security":"tls","tlsSettings":{"serverName":"example.com","certificates":[{"usage":"verify","certificate":[%q]}]},`, cert)
		testXHTTP(t, serverTLS, clientTLS, "stream-up")
	})
	t.Run("reality", func(t *testing.T) {
		target := httptest.NewUnstartedServer(http.NotFoundHandler())
		target.EnableHTTP2 = true
		target.StartTLS()
		defer target.Close()
		key, err := ecdh.X25519().GenerateKey(rand.Reader)
		if err != nil {
			t.Fatal(err)
		}
		enc := base64.RawURLEncoding.EncodeToString
		serverTLS := fmt.Sprintf(`"security":"reality","realitySettings":{"target":"%s","serverNames":["example.org"],"privateKey":"%s","shortIds":["0012"]},`, target.Listener.Addr(), enc(key.Bytes()))
		clientTLS := fmt.Sprintf(`"security":"reality","realitySettings":{"serverName":"example.org","fingerprint":"chrome","publicKey":"%s","shortId":"0012"},`, enc(key.PublicKey().Bytes()))
		testXHTTP(t, serverTLS, clientTLS, "auto")
	})
}

func testXHTTP(t *testing.T, serverTLS, clientTLS, mode string) {
	target := httptest.NewServer(http.HandlerFunc(func(w http.ResponseWriter, r *http.Request) { io.WriteString(w, "xhttp-ok") }))
	defer target.Close()
	serverPort := freePort(t)
	server, err := start([]byte(fmt.Sprintf(`{
      "log":{"loglevel":"none"},
      "inbounds":[{"protocol":"vless","listen":"127.0.0.1","port":%d,
      "settings":{"clients":[{"id":"00000000-0000-4000-8000-000000000001"}],"decryption":"none"},
      "streamSettings":{"network":"xhttp",%s"xhttpSettings":{"path":"/test"}}}],
      "outbounds":[{"protocol":"freedom"}]}`, serverPort, serverTLS)))
	if err != nil {
		t.Fatal(err)
	}
	defer stop(server)
	port := freePort(t)
	entryPort := port
	if binary := os.Getenv("SING_BOX_BIN"); binary != "" {
		entryPort, serverPort = singBridge(t, binary, port, serverPort)
	}
	cfg := fmt.Sprintf(`{
      "log":{"loglevel":"none"},
      "inbounds":[{"listen":"127.0.0.1","port":%d,"protocol":"socks",
      "settings":{"auth":"password","accounts":[{"user":"nl","pass":"test"}],"udp":true,"ip":"127.0.0.1"}}],
      "outbounds":[{"protocol":"vless","settings":{"vnext":[{"address":"127.0.0.1","port":%d,
      "users":[{"id":"00000000-0000-4000-8000-000000000001","encryption":"none"}]}]},
      "streamSettings":{"network":"xhttp",%s"xhttpSettings":{"path":"/test","host":"example.org","mode":"%s"}}}]}`, port, serverPort, clientTLS, mode)
	id, err := start([]byte(cfg))
	if err != nil {
		t.Fatal(err)
	}
	defer stop(id)
	proxy := &url.URL{Scheme: "socks5", Host: fmt.Sprintf("127.0.0.1:%d", port)}
	client := http.Client{Transport: &http.Transport{Proxy: http.ProxyURL(proxy), DisableKeepAlives: true}, Timeout: 8 * time.Second}
	if r, e := client.Get(target.URL); e == nil {
		r.Body.Close()
		t.Fatal("accepted anonymous request")
	}
	if entryPort == port {
		proxy.User = url.UserPassword("nl", "test")
	} else {
		proxy.Host = fmt.Sprintf("127.0.0.1:%d", entryPort)
	}
	resp, err := client.Get(target.URL)
	if err != nil {
		t.Fatal(err)
	}
	body, err := io.ReadAll(resp.Body)
	resp.Body.Close()
	if err != nil || string(body) != "xhttp-ok" {
		t.Fatalf("request failed: %q %v", body, err)
	}
	stop(id)
	again, err := start([]byte(cfg))
	if err != nil {
		t.Fatal(err)
	}
	stop(again)
}

// SING_BOX_BIN adds both sing-box legs used by Android to the local test.
func singBridge(t *testing.T, binary string, socks, server int) (int, int) {
	t.Helper()
	entry, mapping := freePort(t), freePort(t)
	cfg := fmt.Sprintf(`{
      "inbounds":[
        {"type":"socks","tag":"entry","listen":"127.0.0.1","listen_port":%d},
        {"type":"direct","tag":"mapping","listen":"127.0.0.1","listen_port":%d,
         "override_address":"127.0.0.1","override_port":%d}],
      "outbounds":[
        {"type":"socks","tag":"proxy","server":"127.0.0.1","server_port":%d,"username":"nl","password":"test"},
        {"type":"direct","tag":"direct"}],
      "route":{"rules":[{"inbound":["mapping"],"outbound":"direct"}],"final":"proxy"}
    }`, entry, mapping, server, socks)
	path := filepath.Join(t.TempDir(), "config.json")
	if err := os.WriteFile(path, []byte(cfg), 0600); err != nil {
		t.Fatal(err)
	}
	cmd := exec.Command(binary, "run", "-c", path)
	cmd.Stderr = os.Stderr
	if err := cmd.Start(); err != nil {
		t.Fatal(err)
	}
	t.Cleanup(func() { cmd.Process.Kill(); cmd.Wait() })
	for i := 0; i < 100; i++ {
		c, err := net.DialTimeout("tcp", fmt.Sprintf("127.0.0.1:%d", entry), time.Second)
		if err == nil {
			c.Close()
			return entry, mapping
		}
		time.Sleep(20 * time.Millisecond)
	}
	t.Fatal("sing-box did not start")
	return 0, 0
}
