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

// Only programs reaching runtime.GC need to guard against a callback
// collecting while a caller without shadow roots is suspended.
func (c *fn) gcFrame() string {
	if c.collects {
		return "    let gc_scope_ = rt.gc_begin()\n    defer { rt.gc_end(gc_scope_) }\n"
	}
	if c.t.reach.Natives["runtime.GC"] > 0 {
		return "    rt.gc_enter()\n    defer { rt.gc_leave() }\n"
	}
	return ""
}

// Blood locals and registers are invisible to the marker. Save expression
// results, including range operands and hoisted calls, until the enclosing
// statement finishes. A multiple result is unpacked directly into slots.
func (c *fn) gcKeep(value string, typ types.Type) string {
	switch t := typ.Underlying().(type) {
	case *types.Tuple:
		return value
	case *types.Basic:
		if t.Info()&types.IsString == 0 && t.Kind() != types.UnsafePointer && t.Kind() != types.Uintptr {
			return value
		}
	}
	return "rt.gc_keep<" + c.t.typ(typ) + ">(" + value + ")"
}
