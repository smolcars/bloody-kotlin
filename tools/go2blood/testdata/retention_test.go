package interop

import (
	"os"
	"runtime"
	"testing"
	"weak"
)

type Node struct {
	Next *Node
	Data [256]byte
}

func detached() weak.Pointer[Node] {
	n := new(Node)
	n.Next = n
	return weak.Make(n)
}

func TestWeak(t *testing.T) {
	root := &Node{Next: new(Node)}
	root.Next.Data[1] = 9
	live, dead := weak.Make(root.Next), detached()
	if live.Value() != root.Next || dead.Value() == nil {
		t.Fatal("bad initial pointer")
	}
	runtime.GC()
	if live.Value() != root.Next || live.Value().Data[1] != 9 || live != weak.Make(root.Next) {
		t.Fatal("lost strong reference")
	}
	if dead.Value() != nil {
		t.Fatal("cycle retained")
	}
	replacement := detached()
	if dead == replacement || dead.Value() != nil || replacement.Value() == nil {
		t.Fatal("reused weak identity")
	}
	root.Next = nil
	runtime.GC()
	if live.Value() != nil {
		t.Fatal("retained dropped child")
	}
	runtime.KeepAlive(root)
}

var anchor *Node

func TestShared(t *testing.T) {
	anchor = new(Node)
	w := weak.Make(anchor)
	if w.Value() == nil {
		t.Fatal("initially nil")
	}
	runtime.GC()
	if w.Value() != anchor {
		t.Fatal("lost global")
	}
	anchor = nil
	runtime.GC()
	if w.Value() != nil {
		t.Fatal("kept after clearing global")
	}
}

func TestMapRoot(t *testing.T) {
	table := make(map[int]*Node)
	for i := range 300 {
		table[i] = &Node{}
	}
	w := weak.Make(table[44])
	runtime.GC()
	if table[44] == nil || table[44] != w.Value() {
		t.Fatal("lost map entry")
	}
	delete(table, 44)
	runtime.GC()
	if w.Value() != nil {
		t.Fatal("deleted map entry retained")
	}
	runtime.KeepAlive(table)
}

// A growing live set must still be visible after collection. In particular,
// a compiler retaining several MiB per invocation must fail its growth check.
func TestLiveBytes(t *testing.T) {
	heap := func() uint64 {
		runtime.GC()
		var m runtime.MemStats
		runtime.ReadMemStats(&m)
		return m.HeapAlloc
	}
	before := heap()
	kept := make([]byte, 6<<20)
	kept[1] = 17
	held := heap()
	if held < before+(5<<20) || kept[1] != 17 {
		t.Fatal("live heap missed a retained buffer")
	}
	runtime.KeepAlive(kept)
	kept = nil
	if heap()+(5<<20) > held {
		t.Fatal("dropped buffer still counted")
	}
}

func interior() (*byte, weak.Pointer[Node]) {
	n := new(Node)
	n.Data[251] = 74
	return &n.Data[251], weak.Make(n)
}

func TestLiveInterior(t *testing.T) {
	p, w := interior()
	runtime.GC()
	if w.Value() == nil || &w.Value().Data[251] != p || *p != 74 {
		t.Fatal("lost owner of unaligned interior pointer")
	}
	runtime.KeepAlive(p)
}

// The range operand has no source variable, but the next iteration still
// needs its backing array and the second node after the first collection.
func TestRangeRoot(t *testing.T) {
	for i, n := range []*Node{new(Node), new(Node)} {
		runtime.GC()
		if n == nil {
			t.Fatalf("lost range element %d", i)
		}
		fresh := make([]*Node, 2)
		if fresh[1] != nil {
			t.Fatal("new slice is not zeroed")
		}
		runtime.KeepAlive(fresh)
	}
}

func collected() int {
	runtime.GC()
	return 1
}

func withGC(fn func() int) int { return fn() }

func TestGCThroughCallback(t *testing.T) {
	runtime.GC()
	if os.Getenv("BK_NESTED_GC") == "1" {
		withGC(collected)
	}
}

// An argument computed before a nested collection is live until the call.
func TestArgumentRoot(t *testing.T) {
	var seen weak.Pointer[Node]
	makeNode := func() *Node {
		n := new(Node)
		n.Data[1] = 42
		seen = weak.Make(n)
		return n
	}
	check := func(n *Node, v int) {
		other := new(Node)
		if n.Data[1] != 42 || n == other || v != 1 {
			t.Fatal("lost call argument")
		}
		runtime.KeepAlive(other)
	}
	runtime.GC()
	check(makeNode(), collected())
	runtime.GC()
	if seen.Value() != nil {
		t.Fatal("argument retained after the call")
	}
}
