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
// ONLY JETBRAINS: Main.kt:14:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:15:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:16:11: NAMED_PARAMETER_NOT_FOUND
// ONLY OURS: Main.kt:14:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:15:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:16:15: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:18:11: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:18:7: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:19:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:20:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:21:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:22:7: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:25:19: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:18:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:19:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:20:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:21:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:22:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:25:23: NAME_FOR_AMBIGUOUS_PARAMETER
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
// ONLY JETBRAINS: Main.kt:10:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:5:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:6:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:7:11: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:7:7: NO_VALUE_FOR_PARAMETER
// ONLY JETBRAINS: Main.kt:9:11: NAMED_ARGUMENTS_NOT_ALLOWED
// ONLY OURS: Main.kt:10:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:5:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:6:15: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY OURS: Main.kt:9:15: NAMED_ARGUMENTS_NOT_ALLOWED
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
// ONLY JETBRAINS: Main.kt:19:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:20:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:21:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:21:18: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:23:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:24:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:25:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:25:18: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:26:11: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:26:18: NAME_FOR_AMBIGUOUS_PARAMETER
// ONLY JETBRAINS: Main.kt:11:13: warning: PARAMETER_NAME_CHANGED_ON_OVERRIDE
// ONLY JETBRAINS: Main.kt:12:13: warning: PARAMETER_NAME_CHANGED_ON_OVERRIDE
// ONLY JETBRAINS: Main.kt:12:38: warning: PARAMETER_NAME_CHANGED_ON_OVERRIDE
// ONLY JETBRAINS: Main.kt:15:13: warning: PARAMETER_NAME_CHANGED_ON_OVERRIDE
// ONLY JETBRAINS: Main.kt:9:1: warning: DIFFERENT_NAMES_FOR_THE_SAME_PARAMETER_IN_SUPERTYPES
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
