// Package sha256 supplies the digest used for kc's compiler cache and parser corpus.
package sha256

import "hash"

const (
	Size      = 32
	BlockSize = 64
)

//blood:rt.native.sha256_sum
func Sum256(data []byte) [Size]byte

// shortcut: buffer writes for the test harness, switch to streaming
// state if compiler inputs start using this API for large files.
type digest struct{ data []byte }

func New() hash.Hash { return &digest{} }

func (d *digest) Write(p []byte) (int, error) {
	d.data = append(d.data, p...)
	return len(p), nil
}

func (d *digest) Sum(prefix []byte) []byte {
	sum := Sum256(d.data)
	return append(prefix, sum[:]...)
}

func (d *digest) Reset()         { d.data = d.data[:0] }
func (d *digest) Size() int      { return Size }
func (d *digest) BlockSize() int { return BlockSize }
