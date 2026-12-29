// The warnings kotlinc 2.5.0 reports of x.f() that may invoke a property
// f whose type is omitted: the
// property is being inferred, or its inference runs into a cycle, so the
// result depends on the order of inference (KT-76240). Its own
// initializer, val d = O1.d(), is a loop of one, which isn't reported.
fun Int.f(): String = "ext func"
fun String.g(): Boolean = false
fun Int.h(): String = ""

class Foo {
    val f = f()
    fun f() = 42.f() // IMPLICIT_PROPERTY_TYPE_MAKES_BEHAVIOR_ORDER_DEPENDANT
}

// The safe call after it is resolved without the property.
class Holds(val held: (Int) -> Int)
fun Int.first(): Holds? = null

class BeforeSafeCall {
    val first = first()
    fun first() = 42.first() // IMPLICIT_PROPERTY_TYPE_MAKES_BEHAVIOR_ORDER_DEPENDANT
        ?.held(1)
}

class Bar {
    fun g() = "s2".g() // IMPLICIT_PROPERTY_TYPE_MAKES_BEHAVIOR_ORDER_DEPENDANT
    val g = g() // error
}

class Loop(val b1: Boolean, val b2: Boolean) {
    fun k() = h()
    fun h() = if (b1) 42.h() else true // IMPLICIT_PROPERTY_TYPE_MAKES_BEHAVIOR_ORDER_DEPENDANT
    val h = if (b2) h() else false // error
}

object O1 {
    fun d(): Any = Any()
}

object O2 {
    val d = O1.d()
}

class Typed {
    val f5: Int.() -> Unit = {}
    val g5 = f5
    val x = 42.g5()
}

fun Int.g5(): String = ""
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
