// Extension properties that override others are checked as all other properties are.
// CASE: that fit
interface Base<T> { val String.a: Any get() = "B"; var T.b: Any get() = "B"; set(v) { println("B $v") }; val <U : T> U.c: List<U> get() = listOf(this); val T.d: T }
interface I : Base<Number> {
    override val String.a get() = 7
    override var Number.b: Any get() = "I"; set(v) { println("I $v") }
    override val <V : Number> V.c: MutableList<V> get() = mutableListOf(this, this)
}
interface J : Base<Number> { override var String.a: Int get() = 8; set(v) { println("J $v") }; override val Number.d: Nothing get() = error("J") }
open class S : Base<Number> { override val Number.d get() = this; protected open val Int.p get() = 1 }
class A : S(), I { public override val Int.p: Int get() = 2; val seen get() = 1.p }
class B(j: J) : J by j { override val Number.d: Nothing get() = throw IllegalStateException("B") }
class C : J, I { override var String.a: Int get() = 9; set(v) { println("C $v") } }
fun seen(b: Base<Number>) = with(b) {
    1.b = "x"
    println(listOf("".a, 1.b, 1.c, try { 1.d } catch (e: Exception) { e.message }))
}
fun main() {
    seen(A()); seen(B(object : J {})); seen(C()); println(A().seen)
    with(C()) { "".a = 3 }
}
// CASE: types and a val for a var
// NAMES:
interface Base<T> {
    val String.a get() = "B"
    var String.b: Any get() = "B"; set(v) {}
    val T.c: T get() = this
    val <U : T> U.d: List<U> get() = listOf(this)
    val String.e: Any get() = "B"
    var <U : T> U.f: List<U> get() = listOf(this); set(v) {}
    context(t: T) val String.g: T get() = t
    val String.h: Number? get() = null
}
interface I1 : Base<Number> {
    override val String.a get() = 7
    override var String.b: String get() = ""; set(v) {}
    override val Number.c: Any get() = 7
    override val <U : Number> U.d: List<String> get() = listOf()
    override val String.e: Any? get() = null
    override var <U : Number> U.f: MutableList<U> get() = mutableListOf(this); set(v) {}
    context(t: Number) override val String.g: String get() = ""
    override val String.h: Long? get() = 1
}
interface I2 : Base<Number> {
    override val String.b: Any get() = ""
    override var String.a get() = ""; set(v) {}
    override val Number.c: Number get() = 7
    override val <V : Number> V.d: MutableList<V> get() = mutableListOf()
    override val String.e get() = 7
    override val <U : Number> U.f: List<U> get() = listOf(this)
}
abstract class F { open val String.k: Int get() = 1; final override fun toString() = "" ; abstract var Int.z: Int; open lateinit var q: String }
class G : F() { final override val String.k get() = 2L; override val Int.z: Int get() = 1 }
open class H { open val String.k: Int get() = 1 }
open class H2 : H() { final override val String.k get() = 2 }
class H3 : H2() { override val String.k get() = 2 }
// CASE: visibility
// NAMES:
open class A {
    protected open val String.a: Int get() = 1
    open val String.b: Int get() = 1
    @Deprecated("x") open val String.c: Int get() = 1
    open var String.d: Int get() = 1; protected set(v) {}
    open var String.e: Int get() = 1; set(v) {}
    internal open val String.f: Int get() = 1
    open var String.g: Int get() = 1; private set(v) {}
}
class B : A() {
    private override val String.a: Int get() = 1
    protected override val String.b: Int get() = 1
    override val String.c: Int get() = 1
    override var String.d: Int get() = 1; private set(v) {}
    override var String.e: Int get() = 1; protected set(v) {}
    private override val String.f: Int get() = 1
}
class C : A() {
    override var String.a: Int get() = 1; set(v) {}
    override val String.d: Int get() = 1
    internal override val String.b: Int get() = 1
    public override val String.a: Int get() = 1
}
// CASE: visibility of abstract ones and their setters
// NAMES:
abstract class A {
    abstract val String.a: Int
    abstract var String.b: Int
    protected abstract val String.c: Int
    abstract val x: Int
    abstract var String.d: Int
    protected abstract var String.e: Int
    protected abstract var String.f: Int
}
abstract class B : A() {
    protected abstract override val String.a: Int
    protected abstract override var String.b: Int
    public abstract override val String.c: Int
    protected abstract override val x: Int
    protected override var String.d: Int get() = 1; set(v) {}
    override var String.e: Int get() = 1; public set(v) {}
    override var String.f: Int get() = 1; private set(v) {}
}
abstract class C : B() {
    internal abstract override val String.a: Int
    protected abstract override val String.c: Int
    public override var String.b: Int get() = 1; internal set(v) {}
}
// CASE: inherited from several interfaces
// NAMES:
interface X { val String.a: Int; val String.v: Int }
interface Y { val String.a: String; var String.v: Int }
interface Z : X, Y
abstract class Z1 : X, Y
abstract class Z2 : X, Y { override val String.a: Nothing get() = error(""); override val String.v: Int get() = 1 }
interface W { val String.a: Number get() = 1 }
abstract class Z3 : X, W
class Z4(x: X, y: Y) : X by x, Y by y
// CASE: inherited implementations
// NAMES:
interface X { val String.a: Int; fun f(): Int }
interface W { val String.a: Number get() = 1.5 }
interface W2 { val String.a: Number }
interface V { var String.a: Int get() = 2; set(v) {} }
open class O { open val String.a: Number get() = 1.5; open val String.b: Int get() = 1 }
interface P { val String.a: Int; var String.b: Int }
abstract class T1 : X, W { override fun f() = 1 }
class T2 : X, W { override fun f() = 1 }
class T3 : O(), P
class T4(w: W) : X, W by w { override fun f() = 1 }
abstract class T5 : W2, X
class T6 : V, W2
// CASE: of a library
// NAMES:
// FILE: lib/Lib.kt
package lib
interface LI { val String.a: String get() = "L"; var Int.b: Number get() = 1; set(v) {} }
abstract class LC<T> { abstract val T.c: List<T>; open var T.d: T get() = this; protected set(v) {}; internal open var T.e: T get() = this; set(v) {} }
// FILE: Main.kt
import lib.*
class A : LI { override val String.a get() = 7; override var Int.b: Int get() = 1; set(v) {} }
class B : LI { override val Int.b: Number get() = 1; override val String.a: Nothing get() = error("") }
class C : LC<Int>() { override val Int.c: List<Number> get() = listOf(); override val Int.d: Int get() = 1 ;}
class D : LC<Int>() { override val Int.c: MutableList<Int> get() = mutableListOf(); override var Int.d: Int get() = 1; set(v) {} }
class E : LC<Int>() { override val Int.c get() = listOf(this) }
