// CASE: matching
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// OTHER ORDER: ours reports the common sources first, where kotlinc sorts all files by path
// FILE: common.kt
expect class C() {
    fun o(): String
}
expect fun k(): String
fun ok() = C().o() + k()
// FILE: Main.kt
actual class C {
    actual fun o() = "O"
    fun platformOnly() = 1
}
actual fun k() = "K"
fun main() = println(ok())
// CASE: member of the platform's class in common code
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// FILE: common.kt
expect class C() {
    fun o(): String
}
expect fun k(): String
fun ok() = C().o() + k()
fun bad() = C().platformOnly()
// FILE: Main.kt
actual class C {
    actual fun o() = "O"
    fun platformOnly() = 1
}
actual fun k() = "K"
// CASE: no expect declaration
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// FILE: common.kt
expect class C() {
    fun o(): String
}
expect fun k(): String
fun ok() = C().o() + k()
// FILE: Main.kt
actual class C {
    actual fun o() = "O"
}
actual fun k() = "K"
actual fun extra() = 1
// CASE: other return type
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// FILE: common.kt
expect class C() {
    fun o(): String
}
expect fun k(): String
fun ok() = C().o() + k()
// FILE: Main.kt
actual class C {
    actual fun o() = "O"
}
actual fun k() = 1
// CASE: no actual declaration
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// FILE: common.kt
expect class C() {
    fun o(): String
}
expect fun k(): String
fun ok() = C().o() + k()
// FILE: Main.kt
actual class C {
    actual fun o() = "O"
}
// CASE: classes are in beta
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// OTHER ORDER: ours reports the common sources first, where kotlinc sorts all files by path
// FILE: common.kt
expect class C {
    class Nested
}
expect class A
expect fun f()
// FILE: Main.kt
actual class C {
    actual class Nested
}
actual typealias A = Impl
class Impl
actual fun f() {}
// CASE: classes are in beta but asked for
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect class C {
    class Nested
}
expect class A
expect fun f()
// FILE: Main.kt
actual class C {
    actual class Nested
}
actual typealias A = Impl
class Impl
actual fun f() {}
// CASE: return values that may be ignored
// MESSAGES: -Xrender-internal-diagnostic-names -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes -Xreturn-value-checker=check
// FILE: common.kt
@file:MustUseReturnValues
expect class C() {
    fun x(): String
    fun u()
}
expect class D() {
    fun y(): String
}
expect fun f(): String
@IgnorableReturnValue expect fun g(): String
// FILE: Main.kt
@MustUseReturnValues
actual class C actual constructor() {
    @IgnorableReturnValue actual fun x(): String = ""
    @IgnorableReturnValue actual fun u() {}
}
@MustUseReturnValues
open class Base {
    @IgnorableReturnValue fun y(): String = ""
}
@MustUseReturnValues
actual class D : Base()
actual fun f(): String = ""
actual fun g(): String = ""
// CASE: must-use member of an expect interface
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xreturn-value-checker=check
// OTHER ORDER: ours reports the common sources first, where kotlinc sorts all files by path
// FILE: common.kt
@MustUseReturnValues
expect interface A {
    fun foo(): String
    fun bar(): String
}
interface B : A {
    override fun foo(): String
}
// FILE: Main.kt
actual interface A {
    actual fun foo(): String
    actual fun bar(): String
}
fun testPlatform(b: B) {
    b.foo()
    b.bar()
}
// CASE: other annotations
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
annotation class Ann(val s: String = "")
@Ann expect class Same
@Ann expect class Missing
@Ann("1" + "2") expect fun folded()
@Ann("a") expect fun differs()
expect class Members {
    @Ann fun m()
}
@Ann expect class ViaAlias
@Deprecated("x") expect fun skipped()
expect fun param(@Ann x: Int)
// FILE: Main.kt
@Ann actual class Same
actual class Missing
@Ann("12") actual fun folded() {}
@Ann("b") actual fun differs() {}
actual class Members {
    actual fun m() {}
}
class Impl
actual typealias ViaAlias = Impl
actual fun skipped() {}
actual fun param(x: Int) {}
// CASE: equals of an expect supertype
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// FILE: common.kt
expect open class A()
class C : A() {
    fun c() = Unit
}
fun test(a: C, x: Any?) {
    if (a == x) {
        x.c()
    }
}
// FILE: Main.kt
actual open class A actual constructor()
// CASE: warnings in common code
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// OTHER ORDER: ours reports the common sources first, where kotlinc sorts all files by path
// ONLY OURS: common.kt:7:43: warning: ATOMIC_REF_CALL_ARGUMENT_WITHOUT_CONSISTENT_IDENTITY
// FILE: common.kt
expect interface E {
    open abstract fun x(): Int
}
expect class Ref<T>(value: T) {
    fun compareAndSet(expected: T, new: T): Boolean
}
fun use(r: Ref<Int>) = r.compareAndSet(1, 2)
// FILE: Main.kt
actual interface E {
    actual fun x(): Int
}
@Suppress("EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE") actual typealias Ref<T> = java.util.concurrent.atomic.AtomicReference<T>
// CASE: annotations of a Java class
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect annotation class Ann(val p: Int)
annotation class Arr(vararg val v: String)
@Ann(p = 1) expect class Differs
@Ann(p = 3) expect class Same
@Arr("a", "b") expect class SameArray
@Arr("a") expect class OtherArray
// FILE: Main.kt
actual annotation class Ann actual constructor(actual val p: Int)
actual typealias Differs = DiffersImpl
actual typealias Same = SameImpl
actual typealias SameArray = SameArrayImpl
actual typealias OtherArray = OtherArrayImpl
// FILE: DiffersImpl.java
@Ann(p = 2) public class DiffersImpl {}
// FILE: SameImpl.java
@Ann(p = 1 + 2) public class SameImpl {}
// FILE: SameArrayImpl.java
@Arr(v = {"a", "b"}) public class SameArrayImpl {}
// FILE: OtherArrayImpl.java
@Arr(v = "b") public class OtherArrayImpl {}
// CASE: hidden actual function in common code
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun warn(): String
expect fun error(): String
expect fun hidden(): String
fun common() = warn() + error() + hidden()
// FILE: Main.kt
@Deprecated("", level = DeprecationLevel.WARNING)
actual fun warn(): String = "O"
@Deprecated("", level = DeprecationLevel.ERROR)
actual fun error(): String = "K"
@Deprecated("", level = DeprecationLevel.HIDDEN)
actual fun hidden(): String = ""
fun box() = common()
// CASE: hidden actual function in the platform's code
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun warn(): String
expect fun error(): String
expect fun hidden(): String
fun common() = warn() + error() + hidden()
// FILE: Main.kt
@Deprecated("", level = DeprecationLevel.WARNING)
actual fun warn(): String = "O"
@Deprecated("", level = DeprecationLevel.ERROR)
actual fun error(): String = "K"
@Deprecated("", level = DeprecationLevel.HIDDEN)
actual fun hidden(): String = ""
fun box() = hidden()
// CASE: get and charAt of a Java class
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect abstract class B() {
    fun get(index: Int): Char
}
// FILE: Main.kt
actual abstract class B : A()
// FILE: A.java
abstract public class A implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
    public char get(int index) { return 'X'; }
}
// FILE: J.java
abstract public class J implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
}
// CASE: get overridden beside charAt of a Java class
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect abstract class B() {
    open fun get(index: Int): Char
}
expect abstract class KA : B {
    override fun get(index: Int): Char
}
// FILE: Main.kt
actual abstract class B : A()
actual abstract class KA : B()
// FILE: A.java
abstract public class A implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
    public char get(int index) { return 'X'; }
}
// FILE: J.java
abstract public class J implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
}
// CASE: only charAt of a Java class
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect abstract class B() {
    fun get(index: Int): Char
}
// FILE: Main.kt
actual abstract class B : J()
// FILE: A.java
abstract public class A implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
    public char get(int index) { return 'X'; }
}
// FILE: J.java
abstract public class J implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
}
// CASE: get of a Kotlin class
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect abstract class B() {
    fun get(index: Int): Char
}
// FILE: Main.kt
abstract class K : CharSequence {
    override fun get(index: Int): Char = ' '
}
actual abstract class B : K()
// FILE: A.java
abstract public class A implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
    public char get(int index) { return 'X'; }
}
// FILE: J.java
abstract public class J implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
}
// CASE: nested typealias
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: Main.kt:7:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: Main.kt:7:8: EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE
// ONLY OURS: common.kt:5:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:8:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:9:11: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY JETBRAINS: Main.kt:7:18: EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE
// FILE: common.kt
open class IBase {
    typealias A = String
    open fun foo(a: A) {}
}
expect class Base : IBase {
    override fun foo(a: IBase.A)
}
expect class E {
    class I
}
// FILE: Main.kt
actual class Base : IBase() {
    actual override fun foo(a: String) {}
}
class K {
    typealias I = Int
}
actual typealias E = K
// CASE: nested typealias beside a syntax error
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,common:$SRC/broken.kt,jvm:$SRC/Main.kt
// ONLY OURS: Main.kt:1:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: Main.kt:7:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: Main.kt:7:8: EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE
// ONLY OURS: common.kt:5:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:8:1: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY OURS: common.kt:9:11: warning: EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING
// ONLY JETBRAINS: Main.kt:7:18: EXPECT_ACTUAL_INCOMPATIBLE_CLASS_SCOPE
// FILE: common.kt
open class IBase {
    typealias A = String
    open fun foo(a: A) {}
}
expect class Base : IBase {
    override fun foo(a: IBase.A)
}
expect class E {
    class I
}
// FILE: broken.kt
fun broken() {
// FILE: Main.kt
actual class Base : IBase() {
    actual override fun foo(a: String) {}
}
class K {
    typealias I = Int
}
actual typealias E = K
// CASE: other parameter name
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY OURS: common.kt:2:11: NO_VALUE_FOR_PARAMETER
// ONLY OURS: common.kt:2:17: NAMED_PARAMETER_NOT_FOUND
// ONLY JETBRAINS: Main.kt:1:12: EXPECT_ACTUAL_INCOMPATIBLE_PARAMETER_NAMES
// FILE: common.kt
expect fun f(a: Int)
fun g() = f(a = 1)
// FILE: Main.kt
actual fun f(b: Int) {}
// CASE: other parameter name beside an error
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// ONLY JETBRAINS: Main.kt:1:12: EXPECT_ACTUAL_INCOMPATIBLE_PARAMETER_NAMES
// FILE: common.kt
expect fun f(a: Int)
fun g() = f(a = 1)
// FILE: Main.kt
actual fun f(b: Int) {}
val x: Int = ""
// CASE: backing field of an expect property
// NAMES: -Xmulti-platform -Xcommon-sources=$SRC/common.kt
// FILE: common.kt
expect val numbers: List<Int>
    field = mutableListOf()
// CASE: generic typealiases
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/q.kt,jvm:$SRC/Main.kt
// FILE: common.kt
package p

class Box<T>(val v: T)
expect fun f(x: List<String>): Map<String, List<Int>>
expect class C {
    fun g(x: List<Int>): Box<String>
    fun <T> h(x: T, y: Box<List<T?>>): Map<T, Box<Box<T>>>
}
expect fun fn(x: (Int, List<String>) -> Unit, y: (suspend (Int) -> List<Int>)?): Int
expect fun star(x: List<*>, y: Map<String, List<*>>): Int
expect fun nullable(x: List<Int?>?, y: List<String>?): Int
expect fun <T> T.ext(x: List<T>): List<T>
expect fun nested(x: Map<Int, List<Int>>): Int
expect val <T> List<T>.p: Map<T, T>
expect fun box(b: Box<Box<Box<Box<Box<Box<Box<Box<Box<Box<Int>>>>>>>>>>): Int
// FILE: q.kt
package q

import p.Box

typealias T = Int
typealias Own<A> = Map<T, List<A>>
typealias B<T> = Box<T>
private typealias Hidden<X> = Box<X>
typealias ViaHidden<X> = Hidden<Hidden<X>>
class Outer { typealias N<A> = Own<A> }
// FILE: Main.kt
package p

import q.*
import q.B as BB

typealias L<T> = List<T>
typealias M<V> = Map<String, L<V>>
typealias F<A, R> = (A, L<R>) -> Unit
typealias SF<A> = suspend (A) -> L<A>
typealias Swap<A, B> = Map<B, A>
typealias Q<T> = List<T?>

actual fun f(x: L<String>): M<Int> = mapOf("a" to listOf(x.size))
actual class C {
    actual fun g(x: L<Int>): BB<String> = Box(x.toString())
    actual fun <T> h(x: T, y: BB<Q<T>>): Swap<ViaHidden<T>, T> = mapOf(x to Box(Box(x)))
}
actual fun fn(x: F<Int, String>, y: SF<Int>?): Int { x(1, listOf("f")); return 2 }
actual fun star(x: L<*>, y: M<*>): Int = x.size + y.size
actual fun nullable(x: Q<Int>?, y: L<String>?): Int = (x?.size ?: 0) + (y?.size ?: 0)
actual fun <T> T.ext(x: L<T>): L<T> = x + this
actual fun nested(x: Outer.N<Int>): Int = x.size
actual val <T> L<T>.p: Swap<T, T> get() = associateWith { it }
actual fun box(b: BB<BB<BB<BB<BB<BB<BB<BB<BB<BB<Int>>>>>>>>>>): Int = 10

fun main() {
    println(f(listOf("q"))); println(C().g(listOf(1)).v); println(C().h(3, Box(listOf(null)))[3]!!.v.v)
    println(fn({ a, b -> println("$a $b") }, null)); println(star(listOf(1), mapOf())); println(nullable(null, listOf("")))
    println("a".ext(listOf("b"))); println(nested(mapOf())); println(listOf(1).p)
}
// CASE: generic typealiases of other types
// NAMES: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect fun f(x: List<String>): Map<String, List<Int>>
expect fun g(x: Map<Int, String>)
expect fun h(x: List<Int?>)
// FILE: Main.kt
typealias L<T> = List<T>
typealias Swap<A, B> = Map<B, A>
actual fun f(x: L<Int>): Map<String, L<Int>> = mapOf()
actual fun g(x: Swap<Int, String>) {}
actual fun h(x: L<Int>) {}
