// CASE: values and accessors
// NAMES:
val String.a = 1
val String.b: Int = 1
var String.c = 1
val String.d: Int
var String.e: Int get() = 1
var String.f: Int set(value) {}
val String.g: Int = 1
    get() = 2
var String.h: Int = 1
    get() = 2
    set(value) {}
lateinit var String.i: String
lateinit val String.j: String
lateinit var String.k: String get() = ""
val String.l get() { return 1 }
val Missing.m = 1
fun use() = "".a + "".b + "".c + "".d + "".e + "".f + "".g + "".h

// CASE: type parameters
// NAMES:
// ONLY JETBRAINS: Main.kt:10:6: REIFIED_TYPE_PARAMETER_NO_INLINE
// ONLY JETBRAINS: Main.kt:14:10: DECLARATION_CANT_BE_INLINED
// ONLY OURS: Main.kt:10:14: REIFIED_TYPE_PARAMETER_NO_INLINE
// ONLY OURS: Main.kt:14:17: DECLARATION_CANT_BE_INLINED
// ONLY JETBRAINS: Main.kt:7:6: REIFIED_TYPE_PARAMETER_NO_INLINE
// ONLY OURS: Main.kt:7:14: REIFIED_TYPE_PARAMETER_NO_INLINE
val <T> String.a: Int get() = 1
val <T, R : T> R.b: Int get() = 1
val <T, R : List<T>> R.c: Int get() = 1
val <T, R> Map<T, String>.d: Int get() = 1
val <T, T> T.e: Int get() = 1
val <T> Missing<T>.f: Int get() = 1
val <reified T> T.g: Int get() = 1
inline val <reified T> T.h: Boolean get() = "" is T
val <reified T> T.i: Boolean inline get() = "" is T
var <reified T> T.j: Int
    inline get() = 1
    set(value) {}
open class A {
    open inline val <reified T> T.k: Int get() = 1
    inline val <reified T, reified R> Map<T, R>.l: Boolean get() = "" is T
}

// CASE: modifiers of functions
// NAMES:
// ONLY JETBRAINS: Main.kt:13:5: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:13:11: INAPPLICABLE_INFIX_MODIFIER
// ONLY JETBRAINS: Main.kt:1:1: INAPPLICABLE_INFIX_MODIFIER
// ONLY JETBRAINS: Main.kt:2:1: INAPPLICABLE_INFIX_MODIFIER
// ONLY JETBRAINS: Main.kt:3:1: INAPPLICABLE_INFIX_MODIFIER
// ONLY JETBRAINS: Main.kt:5:1: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:1:7: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:2:7: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:3:7: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:5:7: INAPPLICABLE_INFIX_MODIFIER
// ONLY OURS: Main.kt:8:10: EXTENSION_PROPERTY_MUST_HAVE_ACCESSORS_OR_BE_ABSTRACT
infix fun a(x: Int) = x
infix fun String.b() = 1
infix fun String.c(vararg x: Int) = 1
infix fun String.d(x: Int = 1) = x
infix fun String.e(x: Int, y: Int) = x
infix val String.f: Int get() = 1
operator val String.g: Int get() = 1
external val String.h: Int
annotation val String.i: Int get() = 1
infix val j: Int = 1
class A {
    infix fun a(x: Int) = x
    infix fun b() = 1
    operator infix val String.c: Int get() = 1
}

// CASE: members
// NAMES:
// ONLY JETBRAINS: Main.kt:18:5: OVERRIDING_FINAL_MEMBER
// ONLY JETBRAINS: Main.kt:19:16: VIRTUAL_MEMBER_HIDDEN
// ONLY JETBRAINS: Main.kt:20:5: NOTHING_TO_OVERRIDE
// ONLY JETBRAINS: Main.kt:21:5: NOTHING_TO_OVERRIDE
// ONLY JETBRAINS: Main.kt:24:16: VIRTUAL_MEMBER_HIDDEN
// ONLY JETBRAINS: Main.kt:32:32: ABSTRACT_PROPERTY_WITH_GETTER
// ONLY JETBRAINS: Main.kt:33:34: ABSTRACT_PROPERTY_WITH_INITIALIZER
// ONLY JETBRAINS: Main.kt:35:30: INVISIBLE_REFERENCE
// ONLY JETBRAINS: Main.kt:5:25: PROPERTY_INITIALIZER_IN_INTERFACE
// ONLY OURS: Main.kt:18:14: OVERRIDING_FINAL_MEMBER
// ONLY OURS: Main.kt:19:5: VIRTUAL_MEMBER_HIDDEN
// ONLY OURS: Main.kt:20:14: NOTHING_TO_OVERRIDE
// ONLY OURS: Main.kt:21:14: NOTHING_TO_OVERRIDE
// ONLY OURS: Main.kt:24:5: VIRTUAL_MEMBER_HIDDEN
// ONLY OURS: Main.kt:33:34: EXTENSION_PROPERTY_WITH_BACKING_FIELD
// ONLY OURS: Main.kt:5:25: EXTENSION_PROPERTY_WITH_BACKING_FIELD
interface I {
    val String.a: Int
    val String.b: Int get() = 1
    var String.c: Int
    val String.d: Int = 1
    private val String.e: Int get() = 1
}
open class A {
    open val String.a: Int get() = 1
    val String.b: Int get() = 1
    protected open var String.c: Int
        get() = 1
        set(value) {}
    val String.d: Int
}
class B : A() {
    override val String.a: Int get() = 1
    override val String.b: Int get() = 1
    val String.c: Int get() = 1
    override val String.missing: Int get() = 1
    override val Int.a: Int get() = 1
}
class C : A() {
    val String.a: Int get() = 1
    override var String.c: Int
        get() = 1
        set(value) {}
}
abstract class D {
    abstract val String.a: Int
    abstract var String.b: Int
    abstract val String.c: Int get() = 1
    abstract val String.d: Int = 1
}
fun use(c: C) = with(c) { "".c }

// CASE: static accessors
// NAMES:
// ONLY JETBRAINS: Main.kt:13:5: OVERRIDE_CANNOT_BE_STATIC
// ONLY JETBRAINS: Main.kt:15:18: JVM_STATIC_NOT_IN_OBJECT_OR_COMPANION
// ONLY JETBRAINS: Main.kt:3:5: JVM_STATIC_NOT_IN_OBJECT_OR_COMPANION
// ONLY OURS: Main.kt:13:25: OVERRIDE_CANNOT_BE_STATIC
// ONLY OURS: Main.kt:15:29: JVM_STATIC_NOT_IN_OBJECT_OR_COMPANION
// ONLY OURS: Main.kt:3:16: JVM_STATIC_NOT_IN_OBJECT_OR_COMPANION
open class A { open val String.a: Int get() = 1 }
class B {
    @JvmStatic val String.b: Int get() = 1
    companion object : A() {
        @JvmStatic val String.c: Int get() = 1
        @JvmStatic override val String.a: Int get() = 1
    }
}
object C : A() {
    @JvmStatic var String.b: Int
        get() = 1
        set(value) {}
    @JvmStatic override val String.a: Int get() = 1
}
val o = object { @JvmStatic val String.b: Int get() = 1 }

// CASE: an abstract one with a getter
// NAMES:
abstract class D { abstract val String.c: Int get() = 1 }

// CASE: an abstract one with a value
// NAMES:
abstract class D { abstract val String.d: Int = 1 }

// CASE: one of an interface with a value
// NAMES:
interface I { val String.d: Int = 1 }

// CASE: a protected override used outside
// NAMES:
open class A {
    protected open var String.c: Int
        get() = 1
        set(value) {}
}
class C : A() {
    override var String.c: Int
        get() = 1
        set(value) {}
}
fun use(c: C) = with(c) { "".c }
