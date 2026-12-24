package interop

import (
	"bytes"
	"crypto/sha256"
	"hash/maphash"
	"testing"
)

func TestCorpusDigest(t *testing.T) {
	h := sha256.New()
	h.Write([]byte("a"))
	prefix := []byte{1}
	first := h.Sum(prefix)
	want := sha256.Sum256([]byte("a"))
	if first[0] != 1 || !bytes.Equal(first[1:], want[:]) {
		t.Fatal("digest changed the prefix or hashed the wrong bytes")
	}
	h.Write([]byte("bc"))
	want = sha256.Sum256([]byte("abc"))
	if !bytes.Equal(h.Sum(nil), want[:]) {
		t.Fatal("Sum consumed the digest")
	}
	h.Reset()
	want = sha256.Sum256(nil)
	if !bytes.Equal(h.Sum(nil), want[:]) {
		t.Fatal("Reset retained earlier writes")
	}
}

func TestInternHash(t *testing.T) {
	var h maphash.Hash
	seed := maphash.MakeSeed()
	h.SetSeed(seed)
	h.WriteString("a")
	h.Write([]byte("bc"))
	if h.Sum64() != maphash.String(seed, "abc") {
		t.Fatal("the same bytes hashed differently")
	}
	key := new(int)
	maphash.WriteComparable(&h, key)
	got := h.Sum64()
	h.SetSeed(seed)
	h.WriteString("abc")
	maphash.WriteComparable(&h, key)
	if h.Sum64() != got {
		t.Fatal("pointer key changed hash")
	}
}
