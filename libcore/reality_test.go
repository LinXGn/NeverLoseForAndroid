//go:build with_utls

package libcore

import (
	"context"
	"crypto/ecdh"
	"crypto/rand"
	"encoding/base64"
	"io"
	"net"
	"net/http"
	"net/http/httptest"
	"testing"
	"time"

	boxTLS "github.com/sagernet/sing-box/common/tls"
	"github.com/sagernet/sing-box/option"
)

// Use an ephemeral key and local handshake target. No public DNS or remote endpoint.
func TestRealityLoopback(t *testing.T) {
	check := func(err error) {
		t.Helper()
		if err != nil {
			t.Fatal(err)
		}
	}
	target := httptest.NewUnstartedServer(http.NotFoundHandler())
	target.EnableHTTP2 = true
	target.StartTLS()
	defer target.Close()
	ctx, cancel := context.WithTimeout(context.Background(), 10*time.Second)
	defer cancel()
	key, err := ecdh.X25519().GenerateKey(rand.Reader)
	check(err)
	encode := base64.RawURLEncoding.EncodeToString
	const name = "example.org"
	const id = "0012"
	server, err := boxTLS.NewRealityServer(ctx, nil, option.InboundTLSOptions{
		Enabled: true, ServerName: name,
		Reality: &option.InboundRealityOptions{
			Enabled: true, ShortID: []string{id}, PrivateKey: encode(key.Bytes()),
			Handshake: option.InboundRealityHandshakeOptions{
				ServerOptions: option.ServerOptions{
					Server: "127.0.0.1", ServerPort: uint16(target.Listener.Addr().(*net.TCPAddr).Port),
				},
			},
		},
	})
	check(err)
	check(server.Start())
	defer server.Close()
	ln, err := net.Listen("tcp", "127.0.0.1:0")
	check(err)
	defer ln.Close()
	done := make(chan error, 1)
	go func() {
		conn, err := ln.Accept()
		if err != nil {
			done <- err
			return
		}
		defer conn.Close()
		s, err := server.(*boxTLS.RealityServerConfig).ServerHandshake(ctx, conn)
		if err == nil {
			_, err = s.Write([]byte("OK"))
		}
		done <- err
	}()
	client, err := boxTLS.NewRealityClient(ctx, nil, "127.0.0.1", option.OutboundTLSOptions{
		Enabled: true, ServerName: name,
		Reality: &option.OutboundRealityOptions{
			Enabled: true, PublicKey: encode(key.PublicKey().Bytes()), ShortID: id,
		},
		UTLS: &option.OutboundUTLSOptions{Enabled: true, Fingerprint: "chrome"},
	})
	check(err)
	conn, err := net.DialTimeout("tcp", ln.Addr().String(), 5*time.Second)
	check(err)
	defer conn.Close()
	check(conn.SetDeadline(time.Now().Add(10 * time.Second)))
	session, err := client.(*boxTLS.RealityClientConfig).ClientHandshake(ctx, conn)
	check(err)
	b := make([]byte, 2)
	_, err = io.ReadFull(session, b)
	check(err)
	check(<-done)
	if string(b) != "OK" {
		t.Fatal("unexpected application data")
	}
}
