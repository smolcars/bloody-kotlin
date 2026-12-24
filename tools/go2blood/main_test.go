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

func TestMissingNative(t *testing.T) {
	dir := t.TempDir()
	root := filepath.Join(dir, "cmd/kc")
	if err := os.MkdirAll(root, 0700); err != nil {
		t.Fatal(err)
	}
	if err := os.WriteFile(filepath.Join(dir, "go.mod"), []byte("module "+modulePath+"\n\ngo 1.27.2\n"), 0600); err != nil {
		t.Fatal(err)
	}
	const src = "package main\nfunc hostCall()\nfunc main() { hostCall() }\n"
	if err := os.WriteFile(filepath.Join(root, "main.go"), []byte(src), 0600); err != nil {
		t.Fatal(err)
	}
	opts := options{src: dir, roots: "cmd/kc.main", out: filepath.Join(dir, "gen"), os: "linux", arch: "mips64le"}
	if err := run(opts); err == nil || err.Error() != "translation failed with 1 diagnostics" {
		t.Fatalf("expected one unresolved native, got %v", err)
	}
	if _, err := os.Stat(opts.out); !os.IsNotExist(err) {
		t.Fatalf("partial translation published, stat: %v", err)
	}
}

func TestManifestNames(t *testing.T) {
	tr := &Translator{files: map[string]*File{}}
	for _, name := range []string{"package", "workspace"} {
		tr.file("example.nested", name)
		if tr.files["example/nested/"+name+".blood"] != nil {
			t.Errorf("translated %s.go as a Blood manifest", name)
		}
	}
}
