package main

/*
#include <stdint.h>
*/
import "C"
import "unsafe"

//export startXray
func startXray(data *C.char, size C.int) C.int64_t {
	id, err := start(C.GoBytes(unsafe.Pointer(data), size))
	if err != nil {
		return 0
	}
	return C.int64_t(id)
}

//export stopXray
func stopXray(id C.int64_t) { stop(int64(id)) }
