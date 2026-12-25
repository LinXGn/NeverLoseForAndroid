package libcore

import (
	"fmt"
	"net"
	"os"
	"strings"
	"sync"

	"github.com/oschwald/maxminddb-golang"
	C "github.com/sagernet/sing-box/constant"
	"github.com/sagernet/sing-box/option"
)

type geoipReader struct {
	reader *maxminddb.Reader
}

func openGeoIP(path string) (*geoipReader, error) {
	reader, err := maxminddb.Open(path)
	if err != nil {
		return nil, err
	}
	return &geoipReader{reader: reader}, nil
}

func (g *geoipReader) Close() {
	g.reader.Close()
}

func (g *geoipReader) Rules(countryCode string) ([]option.HeadlessRule, error) {
	networks := g.reader.Networks(maxminddb.SkipAliasedNetworks)
	countryMap := make(map[string][]*net.IPNet)
	var (
		ipNet           *net.IPNet
		nextCountryCode string
		err             error
	)
	for networks.Next() {
		ipNet, err = networks.Network(&nextCountryCode)
		if err != nil {
			return nil, fmt.Errorf("failed to get network: %w", err)
		}
		countryMap[nextCountryCode] = append(countryMap[nextCountryCode], ipNet)
	}

	ipNets := countryMap[strings.ToLower(countryCode)]
	if len(ipNets) == 0 {
		return nil, fmt.Errorf("no networks found for country code: %s", countryCode)
	}

	var headlessRule option.DefaultHeadlessRule
	headlessRule.IPCIDR = make([]string, 0, len(ipNets))
	for _, cidr := range ipNets {
		headlessRule.IPCIDR = append(headlessRule.IPCIDR, cidr.String())
	}

	return []option.HeadlessRule{
		{
			Type:           C.RuleTypeDefault,
			DefaultOptions: headlessRule,
		},
	}, nil
}

// LookupRegion reads the same local database as routing. Keep a snapshot so
// replacing a rules file cannot invalidate a memory mapping during a lookup.
func LookupRegion(path, address string) string {
	ip := net.ParseIP(address)
	if ip == nil || !ip.IsGlobalUnicast() || ip.IsPrivate() {
		return ""
	}
	regions.Lock()
	defer regions.Unlock()
	info, err := os.Stat(path)
	if err != nil || info.Size() > 32<<20 {
		return ""
	}
	if regions.reader == nil || !os.SameFile(regions.info, info) || regions.info.ModTime() != info.ModTime() || regions.info.Size() != info.Size() {
		data, err := os.ReadFile(path)
		if err != nil {
			return ""
		}
		reader, err := maxminddb.FromBytes(data)
		if err != nil {
			return ""
		}
		regions.info, regions.reader = info, reader
	}
	var country string
	if regions.reader.Metadata.DatabaseType == "GeoLite2-Country" || strings.Contains(strings.ToLower(regions.reader.Metadata.DatabaseType), "dbip") {
		var record struct {
			Country struct {
				Code string `maxminddb:"iso_code"`
			} `maxminddb:"country"`
		}
		if regions.reader.Lookup(ip, &record) != nil {
			return ""
		}
		country = record.Country.Code
	} else if regions.reader.Lookup(ip, &country) != nil {
		return ""
	}
	return strings.ToUpper(country)
}

var regions struct {
	sync.Mutex
	info   os.FileInfo
	reader *maxminddb.Reader
}
