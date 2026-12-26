// Each part of a qualified name must not double the time to look it up.
// FILE: Deep.kt
package org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x

class Deep(val s: String) {
    class Inner { fun name() = "inner" }
    companion object { const val C = 5 }
}
typealias Alias = Deep
fun top() = "top"
// FILE: Main.kt
fun direct(d: org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep): org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep.Inner =
    if (d.s == "x") org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep.Inner() else error("no")

fun alias(d: org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Alias): String = d.s

fun main() {
    val d: org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep = org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Alias("x")
    println(direct(d).name())
    println(alias(d))
    println(org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep.C)
    println(org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.top())
    val any: Any = d
    println(any is org.example.a.b.c.d.e.f.g.h.i.j.k.l.m.n.o.p.q.r.s.t.u.v.w.x.Deep)
}
