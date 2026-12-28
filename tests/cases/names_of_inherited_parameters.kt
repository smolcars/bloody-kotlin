// CASE: overrides that name parameters otherwise
// NAMES:
interface A { fun f(a: Int, b: String = "") }
interface B : A
interface C { fun f(c: Int, b: String) }
class Renamed : B { override fun f(x: Int, y: String) {} }
class Both : A, C { override fun f(a: Int, b: String) {} }
open class First : A { override fun f(d: Int, b: String) {} }
class Second : First() { override fun f(a: Int, b: String) {} }
class Same : A { override fun f(a: Int, b: String) {} }
class Function : (Int) -> Unit { override fun invoke(x: Int) {} }
class Other { override fun equals(o: Any?) = true }
abstract class Names : List<String> { override fun contains(o: String) = true }
abstract class Entry : MutableMap.MutableEntry<String, String> { override fun setValue(v: String) = v }
abstract class Compares : Comparator<String> { override fun equals(o: Any?) = true }
abstract class OfJava : java.util.AbstractList<String>() { override fun get(i: Int) = "" }
class Outer { interface Inner { fun g(a: Int) } }
val o = object : Outer.Inner { override fun g(b: Int) {} }

// CASE: names that supertypes don't agree on
// NAMES:
interface A { fun foo(x: Int, z: Int) }
interface B { fun foo(y: Int, z: Int) }
interface C : A, B
interface D : A, B { override fun foo(x: Int, z: Int) }
interface E : C
open class Impl { open fun foo(q: Int, z: Int) {} }
class F : Impl(), A
interface Generic<T> { fun foo(x: T, z: Int); fun foo(y: String, z: Int) }
interface G : Generic<Int>, B
interface Sub : A
interface H : Sub, A
fun a(c: C, d: D, e: E, f: F, g: G, h: H) {
    c.foo(1, 2)
    c.foo(x = 1, z = 2)
    c.foo(y = 1, z = 2)
    c.foo(q = 1, z = 2)
    d.foo(x = 1, z = 2)
    d.foo(y = 1, z = 2)
    e.foo(x = 1, 2)
    f.foo(q = 1, z = 2)
    f.foo(x = 1, z = 2)
    g.foo(x = 1, z = 2)
    g.foo(y = "", z = 2)
    h.foo(x = 1, z = 2)
    with(c) { foo(x = 1, z = 2) }
}

// CASE: Java methods that override functions of Kotlin
// NAMES:
interface A { fun foo(x: Int); fun bar(x: Int) }
interface B { fun foo(y: Int); fun bar(x: Int) }
abstract class K : J()
fun a(j: J, k: K) {
    j.foo(x = 1)
    j.foo(y = 1)
    j.foo(p = 1)
    j.bar(x = 1)
    j.own(p = 1)
    k.foo(x = 1)
    k.bar(x = 1)
}
// FILE: J.java
public abstract class J implements A, B {
    @Override public void foo(int p) {}
    @Override public void bar(int p) {}
    public void own(int p) {}
}

// CASE: context parameters
// NAMES: -Xcontext-parameters -Xexplicit-context-arguments
interface A {
    context(x: Int) fun foo(a: Int)
    context(_: Int) fun bar(a: Int)
}
interface B {
    context(y: Int) fun foo(a: Int)
    context(y: Int) fun bar(b: Int)
}
interface C : A, B
class D : A {
    context(z: Int) override fun foo(a: Int) {}
    context(z: Int) override fun bar(b: Int) {}
}
class E : A {
    context(_: Int) override fun foo(a: Int) {}
    context(_: Int) override fun bar(a: Int) {}
}
fun a(c: C, d: D, j: J) {
    c.foo(x = 1, a = 2)
    c.foo(y = 1, a = 2)
    c.bar(y = 1, a = 2)
    d.foo(z = 1, a = 2)
    j.foo(x = 1, a = 2)
    j.foo(y = 1, a = 2)
    j.bar(y = 1, a = 2)
    j.bar(y = 1, b = 2)
}
// FILE: J.java
public class J implements A, B {
    @Override public void foo(int p, int q) {}
    @Override public void bar(int p, int q) {}
}
