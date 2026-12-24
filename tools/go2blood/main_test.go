package main

import (
	"os"
	"path/filepath"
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
