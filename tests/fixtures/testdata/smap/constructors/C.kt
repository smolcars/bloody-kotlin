// The lambdas in the code of constructors: kotlinc numbers those of the parameters, of the superclass's arguments and of the
// delegates before the members', and those of an enum's entries before that of its `init` blocks. The first number of a delegated
// property's code is that of the reference to it.
package c

open class Base(val text: String)

interface Named {
    fun name(): String
}

class Made(val text: String) : Named {
    override fun name() = text
}

class Later(val text: String) {
    operator fun getValue(owner: Any?, property: Any?) = text
}

class Whole(val start: String = 1.let { "a$it" }) : Base(2.let { "b$it" }), Named by Made(3.let { "c$it" }) {
    val member = 4.let { "d$it" }
    val later by Later(5.let { "e$it" })

    init {
        6.let { println("f$it") }
    }

    constructor(n: Int) : this(7.let { "g$it$n" })
}

class DelegateFirst : Named by Made(2.let { "b$it" }), Base(1.let { "a$it" })

enum class Entries(val text: String = 1.let { "a$it" }) {
    First(2.let { "b$it" }) {
        val own = 3.let { "c$it" }
    },
    Second(4.let { "d$it" });

    val member = 5.let { "e$it" }

    init {
        6.let { println("f$it") }
    }

    constructor(n: Int) : this(7.let { "g$it$n" })
}

fun delegated(): Named = object : Named by Made(1.let { "a$it" }) {
    val member = 2.let { "b$it" }

    init {
        3.let { println("c$it") }
    }
}

fun local(): Base {
    class Local(start: String = 1.let { "a$it" }) : Base(2.let { start + it })
    return Local()
}

fun localDelegate(): String {
    val later by Later(1.let { "a$it" })
    return later
}
