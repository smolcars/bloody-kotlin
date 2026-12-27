// `+=` and `-=` on a nullable number, with the operators that the class declares for it.
class Counter(var n: Int?) {
    private operator fun Int?.plus(other: Int): Int? = if (this == null) other * 100 else this.plus(other)
    private operator fun Int?.minus(other: Int): Int? = null

    fun add() { n += 1 }
    fun subtract() { n -= 2 }
    fun local(): Int? {
        var m: Int? = null
        m += 3
        return m
    }
}

fun main() {
    val counter = Counter(null)
    counter.add()
    print("${counter.n} ")
    counter.add()
    print("${counter.n} ")
    counter.subtract()
    println("${counter.n} ${counter.local()}")
}
