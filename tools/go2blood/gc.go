package main

import (
	"go/ast"
	"go/types"
	"strings"
)

// gcLayout identifies words containing pointers in an allocation. Zero
// selects the conservative representation. A string of bits describes
// contiguous 8-byte words, including the padding between fields.
func (t *Translator) gcLayout(typ types.Type) string {
	size, _ := t.sizeof(typ)
	bits := []byte(strings.Repeat("0", int((size+7)/8)))
	var visit func(types.Type, int64)
	visit = func(v types.Type, at int64) {
		switch u := v.Underlying().(type) {
		case *types.Struct:
			for _, f := range t.structOf(v).fields {
				if f.size > 0 {
					visit(f.typ, at+f.off)
				}
			}
		case *types.Array:
			stride, _ := t.sizeof(u.Elem())
			for i := int64(0); i < u.Len(); i++ {
				visit(u.Elem(), at+i*stride)
			}
		case *types.Basic:
			if u.Kind() == types.UnsafePointer || u.Kind() == types.String || u.Kind() == types.Uintptr {
				bits[at/8] = '1'
			}
		case *types.Interface:
			bits[at/8+1] = '1'
		default:
			bits[at/8] = '1'
		}
	}
	if size > 0 {
		visit(typ, 0)
	}
	return t.literal(string(bits))
}

func (c *fn) callsGC(body *ast.BlockStmt) bool {
	found := false
	ast.Inspect(body, func(n ast.Node) bool {
		if id, ok := n.(*ast.Ident); ok && id.Name == "GC" {
			if obj, ok := c.info().Uses[id].(*types.Func); ok && obj.Pkg() != nil && obj.Pkg().Path() == "runtime" {
				found = true
			}
		}
		return !found
	})
	return found
}
