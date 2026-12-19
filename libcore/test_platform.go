package libcore

import (
	"net/netip"
	"os"

	"github.com/sagernet/sing-box/adapter"
	"github.com/sagernet/sing-box/option"
	"github.com/sagernet/sing-tun"
	"github.com/sagernet/sing/common/control"
	"github.com/sagernet/sing/common/logger"
	"github.com/sagernet/sing/common/x/list"
)

// The standalone urlTest box has no platform interface, and sing-box 1.14
// refuses to create its netlink-based network monitor on Android ("netlink
// socket in Android is banned by Google"). Registering a minimal platform
// interface makes the NetworkManager use the platform default-interface
// monitor path instead, so the test box can start.
//
// The main VPN service gets its platform interface from libbox; this one is
// only for TestBox.

type testPlatformInterface struct{}

var _ adapter.PlatformInterface = (*testPlatformInterface)(nil)

func (t *testPlatformInterface) Initialize(networkManager adapter.NetworkManager) error {
	return nil
}

func (t *testPlatformInterface) UsePlatformAutoDetectInterfaceControl() bool { return false }

func (t *testPlatformInterface) AutoDetectInterfaceControl(fd int) error { return nil }

func (t *testPlatformInterface) UsePlatformInterface() bool { return false }

func (t *testPlatformInterface) OpenInterface(options *tun.Options, platformOptions option.TunPlatformOptions) (tun.Tun, error) {
	return nil, os.ErrInvalid
}

func (t *testPlatformInterface) UsePlatformDefaultInterfaceMonitor() bool { return true }

func (t *testPlatformInterface) CreateDefaultInterfaceMonitor(logger logger.Logger) tun.DefaultInterfaceMonitor {
	return &testInterfaceMonitor{}
}

func (t *testPlatformInterface) UsePlatformNetworkInterfaces() bool { return false }

func (t *testPlatformInterface) NetworkInterfaces() ([]adapter.NetworkInterface, error) {
	return nil, os.ErrInvalid
}

func (t *testPlatformInterface) UnderNetworkExtension() bool { return false }

func (t *testPlatformInterface) NetworkExtensionIncludeAllNetworks() bool { return false }

func (t *testPlatformInterface) ClearDNSCache() {}

func (t *testPlatformInterface) RequestPermissionForWIFIState() error { return nil }

func (t *testPlatformInterface) ReadWIFIState() adapter.WIFIState { return adapter.WIFIState{} }

func (t *testPlatformInterface) UsePlatformConnectionOwnerFinder() bool { return false }

func (t *testPlatformInterface) FindConnectionOwner(request *adapter.FindConnectionOwnerRequest) (*adapter.ConnectionOwner, error) {
	return nil, os.ErrInvalid
}

func (t *testPlatformInterface) UsePlatformWIFIMonitor() bool { return false }

func (t *testPlatformInterface) UsePlatformNotification() bool { return false }

func (t *testPlatformInterface) SendNotification(notification *adapter.Notification) error { return nil }

func (t *testPlatformInterface) MyInterfaceAddress() []netip.Addr { return nil }

func (t *testPlatformInterface) UsePlatformNeighborResolver() bool { return false }

func (t *testPlatformInterface) StartNeighborMonitor(listener adapter.NeighborUpdateListener) error {
	return nil
}

func (t *testPlatformInterface) CloseNeighborMonitor(listener adapter.NeighborUpdateListener) error {
	return nil
}

func (t *testPlatformInterface) UsePlatformShell() bool { return false }

func (t *testPlatformInterface) CheckPlatformShell() error { return os.ErrInvalid }

func (t *testPlatformInterface) OpenShellSession(user *adapter.PlatformUser, command string, env []string, term string, rows int32, cols int32) (adapter.ShellSession, error) {
	return nil, os.ErrInvalid
}

func (t *testPlatformInterface) LookupUser(username string) (*adapter.PlatformUser, error) {
	return nil, os.ErrInvalid
}

func (t *testPlatformInterface) LookupSFTPServer() (string, error) { return "", os.ErrInvalid }

func (t *testPlatformInterface) ReadSystemSSHHostKey() ([]byte, error) { return nil, os.ErrInvalid }

func (t *testPlatformInterface) TailscaleHostname() string { return "" }

func (t *testPlatformInterface) UsePlatformBridge() bool { return false }

func (t *testPlatformInterface) CreateBridge(options adapter.BridgeOptions) (adapter.BridgeSession, error) {
	return nil, os.ErrInvalid
}

// testInterfaceMonitor is a no-op default interface monitor: dialing falls back
// to the process default route, which is what the urlTest box needs.
type testInterfaceMonitor struct{}

func (m *testInterfaceMonitor) Start() error { return nil }

func (m *testInterfaceMonitor) Close() error { return nil }

func (m *testInterfaceMonitor) DefaultInterface() *control.Interface { return nil }

func (m *testInterfaceMonitor) OverrideAndroidVPN() bool { return false }

func (m *testInterfaceMonitor) AndroidVPNEnabled() bool { return false }

func (m *testInterfaceMonitor) RegisterCallback(callback tun.DefaultInterfaceUpdateCallback) *list.Element[tun.DefaultInterfaceUpdateCallback] {
	return nil
}

func (m *testInterfaceMonitor) UnregisterCallback(element *list.Element[tun.DefaultInterfaceUpdateCallback]) {
}

func (m *testInterfaceMonitor) RegisterMyInterface(interfaceName string) {}

func (m *testInterfaceMonitor) MyInterfaces() []string { return nil }
