package interop

import (
	"io"
	"os"
	"reflect"
	"runtime/debug"
	"strings"
	"testing"
	"unsafe"
)

type hidden struct{ Self byte }
type holder struct {
	hidden
	private hidden
	copy    byte
}

func (h *holder) clone() byte { return h.copy }

func TestFields(t *testing.T) {
	h := holder{copy: 9}
	v := reflect.ValueOf(&h).Elem()
	f := v.Field(0).Field(0)
	if !f.CanSet() || !f.CanInterface() || v.Field(0).CanInterface() || v.Field(1).Field(0).CanInterface() {
		t.Fatal("wrong access to embedded or private field")
	}
	f.SetUint(6)
	if h.Self != 6 || h.clone() != 9 {
		t.Fatal("field assignment lost")
	}
}

func TestInteriorPointer(t *testing.T) {
	bytes := []byte{5, 6, 7, 8}
	p := &bytes[1]
	v := reflect.ValueOf(bytes).Index(1).Addr()
	if v.Pointer() != uintptr(unsafe.Pointer(p)) || v.Interface().(*byte) != p {
		t.Fatal("pointer identity lost")
	}
	*v.Interface().(*byte) = 21
	if bytes[1] != 21 || bytes[0] != 5 || reflect.ValueOf(p).Elem().Uint() != 21 {
		t.Fatal("pointer alias lost")
	}
}

func TestPosition(t *testing.T) {
	f, err := os.CreateTemp(t.TempDir(), "cursor")
	if err != nil {
		t.Fatal(err)
	}
	defer f.Close()
	if _, err := f.WriteString("abcdef"); err != nil {
		t.Fatal(err)
	}
	if _, err := f.Seek(2, io.SeekStart); err != nil {
		t.Fatal(err)
	}
	buf := make([]byte, 3)
	if n, err := f.ReadAt(buf, 5); err != io.EOF || n != 1 || buf[0] != 'f' {
		t.Fatalf("short read: %d %v %q", n, err, buf)
	}
	if _, err := f.WriteAt([]byte("Z"), 3); err != nil {
		t.Fatal(err)
	}
	if n, err := f.Read(buf); n != 3 || err != nil || string(buf) != "cZe" {
		t.Fatalf("cursor moved: %d %v %q", n, err, buf)
	}
}

func TestFrames(t *testing.T) {
	stack := string(debug.Stack())
	if !strings.Contains(stack, "TestFrames") || !strings.Contains(stack, "interop_test.go:") {
		t.Fatal("missing Go frame or source location")
	}
}
