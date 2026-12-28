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
