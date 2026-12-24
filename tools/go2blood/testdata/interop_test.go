package interop

import (
	"io"
	"os"
	"reflect"
	"runtime"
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
	var raw unsafe.Pointer
	reflect.ValueOf(&raw).Elem().SetPointer(unsafe.Pointer(p))
	if raw != unsafe.Pointer(p) || *(*byte)(raw) != 6 {
		t.Fatal("SetPointer lost the interior offset")
	}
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

func goid() string {
	var buf [48]byte
	n := runtime.Stack(buf[:], false)
	return strings.Fields(string(buf[:n]))[1]
}

func recoveredID() (id, trace string) {
	defer func() { recover() }()
	id, trace = goid(), string(debug.Stack())
	panic("recover")
}

func TestLogicalGoroutine(t *testing.T) {
	owner := goid()
	inside, trace := recoveredID()
	if owner != inside || !strings.Contains(trace, "TestLogicalGoroutine") {
		t.Error("reentrant ownership or caller frame lost across recovery")
	}
	ids := make(chan string)
	seen := map[string]bool{owner: true}
	for range 12 {
		go func() { ids <- goid() }()
		id := <-ids
		if seen[id] {
			t.Fatal("reused goroutine ID")
		}
		seen[id] = true
	}
}

func TestSlicePointers(t *testing.T) {
	b := []byte{1, 2, 3, 4}
	part := b[1:]
	p := unsafe.SliceData(part)
	if p != &b[1] || unsafe.SliceData([]byte(nil)) != nil {
		t.Fatal("wrong first element")
	}
	view := unsafe.Slice(p, 2)
	view[1] = 9
	if len(view) != 2 || cap(view) != 2 || b[2] != 9 || unsafe.Slice((*byte)(nil), 0) != nil {
		t.Fatal("wrong slice backing storage")
	}
}

func TestPrintStack(t *testing.T) {
	f, err := os.CreateTemp(t.TempDir(), "stack")
	if err != nil {
		t.Fatal(err)
	}
	defer f.Close()
	func() {
		old := os.Stderr
		defer func() { os.Stderr = old }()
		os.Stderr = f
		debug.PrintStack()
	}()
	out, err := os.ReadFile(f.Name())
	if err != nil || !strings.Contains(string(out), "TestPrintStack") {
		t.Fatalf("missing frame on stderr: %v", err)
	}
}

func TestNewFileCursor(t *testing.T) {
	f, err := os.CreateTemp(t.TempDir(), "newfile")
	if err != nil {
		t.Fatal(err)
	}
	defer f.Close()
	if _, err := f.WriteString("abcdefgh"); err != nil {
		t.Fatal(err)
	}
	// Use only the new wrapper for I/O. The original owns the descriptor.
	wrapped := os.NewFile(f.Fd(), f.Name())
	done := make(chan error)
	go func() {
		var buf [1]byte
		for range 1000 {
			if _, err := wrapped.ReadAt(buf[:], 2); err != nil {
				done <- err
				return
			}
		}
		done <- nil
	}()
	for range 1000 {
		if pos, err := wrapped.Seek(0, io.SeekCurrent); err != nil || pos != 8 {
			t.Errorf("ReadAt exposed position %d: %v", pos, err)
			break
		}
	}
	if err := <-done; err != nil {
		t.Fatal(err)
	}
	runtime.KeepAlive(wrapped)
}
