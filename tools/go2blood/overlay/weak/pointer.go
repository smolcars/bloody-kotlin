// Package weak identifies allocations without making them roots.
package weak

import "unsafe"

type Pointer[T any] struct{ token uint64 }

//blood:rt.weak_register
func register(at uintptr) uint64

//blood:rt.weak_value
func value(token uint64) uintptr

func Make[T any](p *T) Pointer[T] {
	return Pointer[T]{register(uintptr(unsafe.Pointer(p)))}
}

func (p Pointer[T]) Value() *T {
	return (*T)(unsafe.Pointer(value(p.token)))
}
