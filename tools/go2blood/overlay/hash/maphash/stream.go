package maphash

import "unsafe"

// Hash accumulates the byte sequence used to intern analysis records.
// shortcut: retain the input until Reset, switch to streaming if keys grow large.
type Hash struct {
	seed Seed
	data []byte
}

func (h *Hash) SetSeed(seed Seed) {
	if seed.s == 0 {
		panic("maphash: use of uninitialized Seed")
	}
	h.seed = seed
	h.Reset()
}

func (h *Hash) Seed() Seed {
	if h.seed.s == 0 {
		h.seed = MakeSeed()
	}
	return h.seed
}

func (h *Hash) Reset() { h.data = h.data[:0] }

func (h *Hash) Write(p []byte) (int, error) {
	h.data = append(h.data, p...)
	return len(p), nil
}

func (h *Hash) WriteString(s string) (int, error) {
	h.data = append(h.data, s...)
	return len(s), nil
}

func (h *Hash) Sum64() uint64 { return String(h.Seed(), string(h.data)) }

// Only pointer identity is used. A call with another key type must fail
// translation until its equality and hashing rules are supported.
func WriteComparable[T any](h *Hash, p *T) {
	v := uintptr(unsafe.Pointer(p))
	for range 8 {
		h.data = append(h.data, byte(v))
		v >>= 8
	}
}
