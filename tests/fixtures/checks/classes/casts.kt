// A value that is used as an interface is cast to it: R8 checks the types where branches join, and it may not have the library's.
interface Collector {
    fun report(message: String)
}

class Printing : Collector {
    override fun report(message: String) = println(message)
}

class Casts {
    fun branch(b: Boolean, c: Collector): Collector = if (b) c else Printing()

    fun choice(i: Int, c: Collector): Collector = when (i) {
        0 -> Printing()
        else -> c
    }

    fun fallback(c: Collector?): Collector = c ?: Printing()

    fun direct(): Collector = Printing()
}
