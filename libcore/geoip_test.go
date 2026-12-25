package libcore

import "testing"

const testRegions = "../app/src/main/assets/dbip-country-lite-202612.mmdb"

func TestLookupRegion(t *testing.T) {
	// Expected records from the bundled December snapshot, including anycast IPs.
	for ip, want := range map[string]string{
		"8.8.8.8": "US", "2001:4860:4860::8888": "CA",
		"127.0.0.1": "", "192.168.0.1": "", "fc00::1": "", "::1": "",
		"HK01": "", "example.org": "",
	} {
		if got := LookupRegion(testRegions, ip); got != want {
			t.Errorf("%s: got %q, want %q", ip, got, want)
		}
	}
}

func BenchmarkLookupRegion(b *testing.B) {
	LookupRegion(testRegions, "8.8.8.8")
	b.ResetTimer()
	for i := 0; i < b.N; i++ {
		LookupRegion(testRegions, "8.8.8.8")
	}
}
