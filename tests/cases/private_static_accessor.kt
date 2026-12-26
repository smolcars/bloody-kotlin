// The written accessor of a private property is a private static method, in an
// object with @JvmStatic and at the top level. Other classes call its access method.
object Single {
    @JvmStatic private var count: Int = 1
        set(value) { field = value * 2 }
    @JvmStatic private val seven: Int get() = 7
    fun f() = object { fun f(): Int { count = 4; count += 1; return seven + count } }.f()
}

class Host {
    companion object {
        @JvmStatic private val seven: Int get() = 7
        @JvmStatic private var count: Int = 7
            set(value) { field = value + 1 }
        fun f() = object { fun f(): Int { count = 3; return seven + count } }.f()
    }
    fun f() = object { fun f(): Int { count = 5; count++; return seven + count } }.f()
}

private var top: String = "t"
    set(value) { field = "$value!" }
private var number: Int = 1
    get() = field + 1
    set(value) { field = value * 10 }

class Other {
    fun f(): String {
        top = "o"
        top += "p"
        number++
        number -= 3
        val r = ::top
        r.set(r.get() + "r")
        return top + number
    }
}

fun main() {
    println(Single.f())
    println(Host.f())
    println(Host().f())
    println(Other().f())
}
