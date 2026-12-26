package main

import (
	"bytes"
	"sync"
	"sync/atomic"

	"github.com/xtls/xray-core/core"
	_ "github.com/xtls/xray-core/main/distro/all"
)

// Service and concurrent URL tests each own their instance.
var running sync.Map
var sequence atomic.Int64

func start(config []byte) (int64, error) {
	parsed, err := core.LoadConfig("json", bytes.NewReader(config))
	if err != nil {
		return 0, err
	}
	instance, err := core.New(parsed)
	if err != nil {
		return 0, err
	}
	// Start can fail after opening a listener. Roll back partially started features.
	if err := instance.Start(); err != nil {
		instance.Close()
		return 0, err
	}
	id := sequence.Add(1)
	running.Store(id, instance)
	return id, nil
}

func stop(id int64) {
	if instance, ok := running.LoadAndDelete(id); ok {
		instance.(*core.Instance).Close()
	}
}
func main() {}
