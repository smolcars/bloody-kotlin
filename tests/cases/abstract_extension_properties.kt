// CASE: an abstract one with a getter
// NAMES:
// ONLY OURS: Main.kt:1:29: ABSTRACT_PROPERTY_WITH_GETTER
// ONLY JETBRAINS: Main.kt:1:47: ABSTRACT_PROPERTY_WITH_GETTER
abstract class A { abstract val String.a: Int get() = 1 }

// CASE: an abstract one with accessors
// NAMES:
// ONLY OURS: Main.kt:1:29: ABSTRACT_PROPERTY_WITH_SETTER
// ONLY OURS: Main.kt:1:29: ABSTRACT_PROPERTY_WITH_GETTER
// ONLY JETBRAINS: Main.kt:3:5: ABSTRACT_PROPERTY_WITH_SETTER
// ONLY JETBRAINS: Main.kt:2:5: ABSTRACT_PROPERTY_WITH_GETTER
abstract class A { abstract var String.a: Int
    get() = 1
    set(value) {}
}

// CASE: an abstract one with a setter
// NAMES:
// ONLY OURS: Main.kt:1:29: ABSTRACT_PROPERTY_WITH_SETTER
// ONLY JETBRAINS: Main.kt:2:5: ABSTRACT_PROPERTY_WITH_SETTER
abstract class A { abstract var String.a: Int
    set(value) {}
}

// CASE: an abstract one with accessors without bodies
// NAMES:
abstract class A { abstract var String.a: Int
    get
    set
}

// CASE: an abstract one with a value
// NAMES:
abstract class A { abstract val String.a: Int = 1 }
fun use(a: A) = with(a) { "".a + 1 }

// CASE: an abstract one with a value and a getter
// NAMES:
abstract class A { abstract val String.a: Int = 1
    get() = 1
}

// CASE: an abstract one without a type
// NAMES:
abstract class A { abstract val String.a }

// CASE: an abstract one with a private setter
// NAMES:
abstract class A { abstract var String.a: Int
    private set
}

// CASE: an abstract one of another class
// NAMES:
// ONLY OURS: Main.kt:2:21: ABSTRACT_PROPERTY_IN_NON_ABSTRACT_CLASS
// ONLY OURS: Main.kt:1:20: ABSTRACT_PROPERTY_IN_NON_ABSTRACT_CLASS
// ONLY JETBRAINS: Main.kt:2:12: ABSTRACT_PROPERTY_IN_NON_ABSTRACT_CLASS
// ONLY JETBRAINS: Main.kt:1:11: ABSTRACT_PROPERTY_IN_NON_ABSTRACT_CLASS
class A { abstract val String.a: Int }
object O { abstract val String.a: Int }

// CASE: an abstract one of an enum class
// NAMES:
enum class A { B { override val String.a: Int get() = 1 }; abstract val String.a: Int }
fun main() = with(A.B) { println("".a) }

// CASE: modifiers of one outside a class
// NAMES:
abstract val String.a: Int
open val String.b: Int get() = 1
override val String.c: Int get() = 1

// CASE: one of an interface with a value
// NAMES:
interface I { val String.a: Int = 1 }

// CASE: one of an interface with a value and a getter
// NAMES:
interface I { val String.a: Int = 1
    get() = 2
}

// CASE: a private one of an interface
// NAMES:
interface I {
    private val String.a: Int
    private val String.b: Int get() = 1
    private abstract val String.c: Int
    abstract val String.d: Int
    final val String.e: Int get() = 1
}

// CASE: one that an anonymous object lacks
// NAMES:
abstract class A { abstract val String.a: Int }
val o = object : A() { }
class B : A()

// CASE: abstract ones of expected classes
// NAMES: -Xexpect-actual-classes -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt
// FILE: common.kt
expect abstract class A { abstract val String.a: Int }
expect sealed class S { abstract var String.a: Int }
expect interface I { abstract val String.a: Int; val String.b: Int }
// FILE: Main.kt
actual abstract class A { actual abstract val String.a: Int }
actual sealed class S { actual abstract var String.a: Int }
actual interface I { actual abstract val String.a: Int; actual val String.b: Int }

// CASE: an abstract one of a class in a lambda that is checked twice
// NAMES:
fun u(f: () -> Unit) = f()
fun <T> id(f: () -> T): T = f()
fun f() = u {
    return@u id {
        abstract class A { abstract val String.a: Int }
        abstract class B { abstract var String.a: Int }
        1
    }
}

// CASE: an abstract one with an external getter
// NAMES:
// ONLY OURS: Main.kt:2:14: EXTERNAL_DECLARATION_CANNOT_BE_ABSTRACT
// ONLY JETBRAINS: Main.kt:2:5: EXTERNAL_DECLARATION_CANNOT_BE_ABSTRACT
abstract class A {
    abstract val String.a: Int
        external get
}

// CASE: an abstract one with a delegate
// NAMES:
// ONLY OURS: Main.kt:5:14: ABSTRACT_DELEGATED_PROPERTY
// ONLY OURS: Main.kt:4:5: DELEGATED_PROPERTY_IN_INTERFACE
// ONLY OURS: Main.kt:2:29: ABSTRACT_DELEGATED_PROPERTY
// ONLY JETBRAINS: Main.kt:5:35: ABSTRACT_DELEGATED_PROPERTY
// ONLY JETBRAINS: Main.kt:4:26: DELEGATED_PROPERTY_IN_INTERFACE
// ONLY JETBRAINS: Main.kt:2:50: ABSTRACT_DELEGATED_PROPERTY
class D { operator fun getValue(x: Any?, p: Any?) = 1 }
abstract class A { abstract val String.a: Int by D() }
interface I {
    val String.a: Int by D()
    abstract val String.b: Int by D()
}

// CASE: abstract properties and those of interfaces with a delegate
// NAMES:
// ONLY OURS: Main.kt:5:14: ABSTRACT_DELEGATED_PROPERTY
// ONLY OURS: Main.kt:4:5: DELEGATED_PROPERTY_IN_INTERFACE
// ONLY OURS: Main.kt:2:29: ABSTRACT_DELEGATED_PROPERTY
// ONLY JETBRAINS: Main.kt:5:28: ABSTRACT_DELEGATED_PROPERTY
// ONLY JETBRAINS: Main.kt:4:19: DELEGATED_PROPERTY_IN_INTERFACE
// ONLY JETBRAINS: Main.kt:2:43: ABSTRACT_DELEGATED_PROPERTY
class D { operator fun getValue(x: Any?, p: Any?) = 1 }
abstract class A { abstract val a: Int by D() }
interface I {
    val a: Int by D()
    abstract val b: Int by D()
}
