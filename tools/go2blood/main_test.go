package main

import (
	"go/constant"
	"go/types"
	"os"
	"path/filepath"
	"runtime"
	"testing"
)

func TestExistingOutput(t *testing.T) {
	dir := t.TempDir()
	before := filepath.Join(dir, "keep")
	if err := os.WriteFile(before, []byte("keep"), 0600); err != nil {
		t.Fatal(err)
	}
	if err := new(Translator).write(dir); err == nil {
		t.Fatal("accepted an existing directory")
	}
	if b, err := os.ReadFile(before); err != nil || string(b) != "keep" {
		t.Fatal("existing output changed")
	}
}

// Go libraries use runtime.GOARCH in constant expressions even when
// go2blood selected their portable, assembly-free source files.
func TestHostArchitecture(t *testing.T) {
	dir := t.TempDir()
	for name, text := range map[string]string{
		"go.mod":         "module " + modulePath + "\n\ngo 1.27.2\n",
		"probe/probe.go": "package probe\nimport \"runtime\"\nconst CPU = runtime.GOARCH\n",
	} {
		file := filepath.Join(dir, name)
		if err := os.MkdirAll(filepath.Dir(file), 0700); err != nil {
			t.Fatal(err)
		}
		if err := os.WriteFile(file, []byte(text), 0600); err != nil {
			t.Fatal(err)
		}
	}
	opts := options{src: dir, overlay: "overlay", os: "linux", arch: "mips64le"}
	path := modulePath + "/probe"
	prog, err := load(opts, nil, path)
	if err != nil {
		t.Fatal(err)
	}
	p := prog.Packages[path]
	if len(p.Errors) != 0 {
		t.Fatal(p.Errors)
	}
	if cpu := p.Types.Scope().Lookup("CPU").(*types.Const).Val(); constant.StringVal(cpu) != runtime.GOARCH {
		t.Fatalf("GOARCH = %v, want %q", cpu, runtime.GOARCH)
	}
}
