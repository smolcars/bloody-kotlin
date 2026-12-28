// CASE: a lateinit field
// NAMES:
val b: Number
    lateinit field: Int?
val c: Number
    lateinit field: Int
class K {
    val d: Number
        lateinit field: Int?
}
// CASE: hidden invoke without another class
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
@Deprecated("", level = DeprecationLevel.HIDDEN)
object O {
    operator fun invoke() { }
}

@Deprecated("", level = DeprecationLevel.HIDDEN)
class B private constructor() {
    companion {
        operator fun invoke() { }
    }
}

class C private constructor() {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    companion object {
        operator fun invoke() { }
    }
}

interface I {
    @Deprecated("", level = DeprecationLevel.HIDDEN)
    companion object {
        operator fun invoke() { }
    }
}

fun test() {
    O()
    B()
    C()
    I()
}
// CASE: expect and actual outside multiplatform
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
expect class E
actual class E
expect fun k(x: Int)
actual fun k(x: Int) {}
expect fun k(x: String)
fun m() {
    expect fun() {}
    actual fun() {}
}
// CASE: class types with unresolved arguments
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class Bar<S>
fun <T> id(x: T) = x
fun t(q: Bar<Err>, r: List<Err>) {
    val a = id(q)
    val b = id(r)
    q.foo()
    r.size
}
// CASE: inner typealiases, an error, used with their class's arguments
// NAMES:
class Cell<T>(val x: T)
open class C<T> {
    inner class D
    inner typealias DA = D
    inner typealias CT = Cell<T>
}
class Derived : C<Int>() {
    val a: CT = Cell(42)
}
fun test1(x: C<Int>.DA) = x
val b: C<String>.CT = Cell("")
// CASE: private inline function called from a public one
// NAMES:
// OTHER COLUMNS: Main.kt:3:11 Main.kt:7:23
private inline fun hidden() {}
inline fun shown() {
    hidden()
}
class C {
    private inline fun p() {}
    inline fun q() = p()
}
// CASE: member of a recursive call's value
// NAMES:
// OTHER COLUMNS: Main.kt:5:18
fun main() {
    fun f() = run {
        class C {
            private fun foo() {
                f().foo()
            }
        }
        C()
    }
}
// CASE: argument for a projected-out parameter
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class A<T> { fun foo(vararg x: T) {} }
fun test(a: A<out CharSequence>, f: Function1<*, *>) {
    a.foo("", "")
    f(1)
}
// CASE: platform object expression type in a public declaration
// NAMES:
interface I { fun foo(): String }
fun bar() = java.util.Collections.singletonList(object : I {
    override fun foo() = ""
    fun baz() = ""
}).get(0)
fun main() {
    bar().baz()
    bar().foo()
    val s: String = bar()
}
// CASE: an object expression's members in a constructor's header
// NAMES:
// OTHER COLUMNS: Main.kt:7:32
fun A.foobar() = 3
class A {
    fun foo() = 1
    constructor(x: Any?)
    constructor() : this(object {
        fun bar() = foo() + this@A.foo() +
                    foobar() + super@A.hashCode()
    })
    constructor(x: Int, y: Any = object {
        fun bar() = foo() + this@A.foo() + foobar()
    })
}
// CASE: an invoke extension of a class in its constructor's header
// NAMES:
open class C(val x: Int)
class D : C {
    constructor() : super(
            {
                val s = ""
                s()
                ""()
                42
            }())
    operator fun String.invoke() { }
}
// CASE: secondary constructors of an object
// NAMES:
// ONLY JETBRAINS: Main.kt:6:28: NONE_APPLICABLE
// OTHER COLUMNS: Main.kt:2:26
object A2 {
    constructor(x: Int = "", y: Int) : this(x * y) {
        val s: String = 1
    }
    constructor(x: String) : super()
    constructor(x: Long) : this()
}
// CASE: Suppress before and in a class that ends on the same line
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "NOTHING"
open class Base { companion object { const val DIAG = "INITIALIZER_TYPE_MISMATCH" } }
class C : Base() {}; @Suppress(DIAG) val shown: Int = ""
@Suppress("INITIALIZER_TYPE_MISMATCH") class D : Base() {}; val other: Int = ""
@Suppress("INITIALIZER_TYPE_MISMATCH") class E(val a: Int = 1) {}; val third: Int = ""
// CASE: constants in Suppress in a class without a body
// NAMES:
// OTHER COLUMNS: Main.kt:3:51 Main.kt:6:38 Main.kt:8:56
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
open class Base { companion object { const val DIAG = "NOTHING" } }
class Parameters(@Suppress(DIAG) val shown: Int = "") : Base()
class Further(
    val x: Int,
    @Suppress(DIAG) val shown: Int = "",
) : Base()
fun f() { class Local(@Suppress(DIAG) val shown: Int = "") : Base() }
class Without(@Suppress(DIAG) val hidden: Int = "")
// CASE: constants in Suppress after a class on the same line
// NAMES:
// OTHER COLUMNS: Main.kt:8:45
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
const val DIAG = "INITIALIZER_TYPE_MISMATCH"
const val OTHER = "NOTHING"
open class Base { companion object { const val DIAG = "NOTHING"; const val OTHER = "INITIALIZER_TYPE_MISMATCH" } }
object Quiet : Base() {}; @Suppress(DIAG) val hidden: Int = ""
object Loud : Base() {}; @Suppress(OTHER) val shown: Int = ""
class Without : Base(); @Suppress(DIAG) val hidden2: Int = ""
class Without2 : Base(); @Suppress(OTHER) val shown2: Int = ""
class With(@Suppress(DIAG) val shown: Int = "",
    @Suppress(OTHER) val hidden: Int = ""
) : Base(); @Suppress(OTHER) val shown3: Int = ""
fun <T> id(x: T, f: () -> Unit) = x
val e = id(object : Base() {}) { @Suppress(DIAG) val hidden: Int = ""
    @Suppress(OTHER) val shown: Int = "" }
// CASE: a suppressed DSL scope violation in a local class's constructor
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
@DslMarker annotation class M
@M class Outer { fun a() = 1 }
@M class Inner
fun outer(f: Outer.() -> Unit): Int { Outer().f(); return 1 }
fun inner(f: Inner.() -> Unit): Int { Inner().f(); return 1 }
fun f() {
    class L(@Suppress("DSL_SCOPE_VIOLATION") val x: Int = outer { inner { a() } })
    class K @Suppress("DSL_SCOPE_VIOLATION") constructor(val x: Int = outer { inner { a() } })
    @Suppress("DSL_SCOPE_VIOLATION") class H(
        val x: Int = outer {
            inner { a() }
        }
    )
    class S(val x: Int = outer { inner { a() } })
    class T<@Suppress("DSL_SCOPE_VIOLATION") X>(val x: Int = outer { inner { a() } })
}
// CASE: local class types approximated in public declarations
// NAMES:
open class Base
fun <T> run(f: () -> T): T = f()
fun f() = run { class L : Base() { val x = 1 }; L() }
fun g() = f().x
private fun p() = run { class L2 : Base() { val y = 1 }; L2() }
fun q() = p().y
fun r() = object {
    inner class D { fun m() = run { class L3 : Base() { val z = 1 }; L3() } }
    fun s() = D().m().z
}
// CASE: NonError class literal
// UNSUPPORTED: Class literal on 'NonError' is not supported.
// kotlinc doesn't let the command line turn this feature on.
// OPTIONS: -XXLanguage:+RichErrors
fun test() {
    NonError::class
}
// CASE: NonError class literal by another name
// UNSUPPORTED: Class literal on 'NonError' is not supported.
// kotlinc doesn't let the command line turn this feature on.
// OPTIONS: -XXLanguage:+RichErrors
typealias NE = NonError
fun test() {
    NE::class
}
// CASE: internal constructor of another module
// NAMES:
val a = UInt()
val b = UInt(1)
// CASE: function past a constructor the arguments don't map to
// NAMES:
class A private constructor(x: Boolean, y: Int)
fun A(y: Int) {}
class B(x: Boolean, y: Int)
fun B(y: Int) {}
fun test() {
    A("1")
    B("1")
    B(true, 1)
}
// CASE: invisible class value
// NAMES:
// ONLY JETBRAINS: Main.kt:10:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:8:5: warning: UNUSED_EXPRESSION
// ONLY JETBRAINS: Main.kt:9:5: warning: UNUSED_EXPRESSION
class Some {
    private class Private {
        class Public
    }
    protected class Prot
}
fun main() {
    Some.Private
    Some.Private.Public
    Some.Prot
}
// CASE: local class ctor gives way
// NAMES:
// ONLY OURS: Main.kt:12:7: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:5: NONE_APPLICABLE
class X(x: String) {
    companion object { operator fun invoke() {} }
}
class Z(s: String)
fun test() {
    class X(y: Int)
    X("")
    X(1)
    X()
    class Z(i: Int)
    Z("")
    Z(true)
}
// CASE: extension call on a captured read
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class G<T : CharSequence>(val x: T)
fun f(c: G<*>, d: G<out String>, i: G<StringBuilder>) {
    c.x.plus("!")
    d.x.plus("!")
    i.x.plus("!")
}
// CASE: array class literal of another type
// NAMES:
// OTHER COLUMNS: Main.kt:2:40
import kotlin.reflect.KClass
fun f5(): KClass<Array<Any>> = Array<*>::class
// CASE: enum entry body that doesn't implement
// NAMES:
enum class E {
    A { override fun f() = 1 },
    B { };
    abstract fun f(): Int
}
// CASE: property and classifiers of one name
// NAMES:
// OTHER COLUMNS: Main.kt:1:1 Main.kt:2:1 Main.kt:3:1
val Test4 = null
class Test4
interface Test4
// CASE: star import of an enum entry
// NAMES:
// OTHER COLUMNS: Main.kt:2:1
package a
import a.E.E2.*
enum class E { E1, E2 }
// CASE: expect written on an expect class's members
// NAMES:
expect class E {
    expect fun f()
    expect val x: Int
}
// CASE: several classes of an enum class
// NAMES:
open class C2
open class C3
enum class H : Any(), C2()
enum class I : C2(), C3()
enum class J : C2(), Any()
// CASE: Object's own members of a class that names Object
// NAMES:
class A : Object() {
    protected override fun clone(): Any = this
    fun f() = notifyAll()
}
interface I : Object
class B
fun g(a: A, i: I, b: B) { a.notify(); i.wait(); b.notify() }
// CASE: import of an enum's entries
// NAMES:
import MyEnum.entries
enum class MyEnum { A }
val entries = "local str"
fun test() {
    val l: List<MyEnum> = entries
    val s: String = entries
}
// CASE: not-null assertion of null
// NAMES:
class A { fun m1() = true }
fun f1(x: A?) {
    if (x == null) {
        x!!.m1()
        x.m1()
    }
}
fun f2(x: A?) {
    if (x == null) {
        x!!
        x.m1()
    }
}
// CASE: lateinit destructuring entries
// NAMES:
data class Person(val fullName: String, val age: Int)
fun d(person: Person) {
    var (a, lateinit b) = person
    val (lateinit c, d) = person
}
// CASE: constructors whose parameter types only erase alike
// NAMES:
// OTHER COLUMNS: Main.kt:1:1
class M(a: () -> Unit) {
    constructor(b: () -> String) : this(a = {})
}
// CASE: constructors with the same parameter types
// NAMES:
class M(a: () -> Unit) {
    constructor(c: Int) : this(a = {})
    constructor(d: Int) : this(a = {})
}
// CASE: function named as a class with a private constructor
// NAMES:
// OTHER COLUMNS: Main.kt:2:6 Main.kt:8:1
fun En() = 239
enum class En {
    ENTRY,
    SUBCLASS { };
    fun ENTRY() = 42
}
fun Cl(s: String) = 1
class Cl private constructor(s: String)
// CASE: constructors in an object and an enum entry
// NAMES:
object A {
    constructor()
}
enum class B {
    X() {
        constructor()
    }
}
// CASE: enum statics in an entry's body
// NAMES:
// ONLY OURS: Main.kt:7:13: warning: RETURN_VALUE_NOT_USED
enum class E(val p: E?) {
    Foo(null),
    Quux(Foo) {
        init {
            values()
            valueOf("Foo")
            entries
        }
    };
}
// CASE: written any, with -jvm-target 17
// NAMES: -jvm-target 17
// OTHER COLUMNS: Main.kt:1:7
value class V(val x: Int) : Any
// CASE: written any, with -jvm-target 17 -XXLanguage:+FullValueClasses
// NAMES: -jvm-target 17 -XXLanguage:+FullValueClasses
value class V(val x: Int) : Any
