// A jump out of a lambda runs the finally block of the object that the inline function was called on.

class Reader(val name: String) {
    var open = 0

    inline fun <T> read(block: () -> T): T {
        open++
        try { return block() } finally { open-- }
    }
    inline fun <T> with(other: Reader, block: () -> T): T = read { other.read { try { block() } finally { log += "$name-${other.name} " } } }
    inline fun <T> Reader.also(block: Reader.() -> T): T { open += 2; try { return block() } finally { open -= 2; log += "$name/${this@Reader.name} " } }

    fun other(from: Reader): Int { from.read { return 1 } }
    fun self(): Int { read { return 2 } }
    fun nested(from: Reader): Int { from.read { read { from.with(this) { return 3 } } } }
    fun loop(from: Reader): Int {
        var n = 0
        for (i in 0..3) from.read { read { if (i == 1) continue; if (i == 3) break; n += open + from.open } }
        return n
    }
    fun extended(from: Reader): Int { from.also { this@Reader.also { return open } } }

    inner class Part {
        inline fun <T> hold(block: () -> T): T { open += 5; try { return block() } finally { open -= 5; log += "$name " } }
        fun outer(from: Reader): Int { this@Reader.read { from.read { read { return 4 } } } }
        fun both(other: Part): Int { other.hold { hold { return 5 } } }
    }
}

@JvmInline value class Id(val n: Int) {
    inline fun <T> use(block: (Int) -> T): T = try { block(n) } finally { log += "id$n " }
}

var log = ""
inline fun <T> Reader.extension(n: Int, block: Reader.() -> T): T { open += n; try { return block() } finally { open -= n; log += "$name$n " } }
inline fun <T> top(reader: Reader, block: (Reader) -> T): T { reader.open++; try { return block(reader) } finally { reader.open--; log += "top${reader.name} " } }

fun first(from: Reader): Int { from.read { return 1 } }
fun mixed(a: Reader, b: Reader): Int { a.extension(2) { b.extension(3) { top(this) { top(a) { return it.open } } } } }
fun loops(a: Reader, b: Reader): Int {
    var sum = 0
    for (i in 0..3) a.extension(i) { b.extension(i) { if (i == 1) continue; if (i == 3) break; sum += open } }
    return sum
}
fun ids(): Int { Id(1).use { x -> Id(2).use { y -> return x * 10 + y } } }

fun main() {
    val (a, b) = listOf(Reader("a"), Reader("b"))
    val tests = listOf(
        { a.other(b) }, { a.self() }, { a.nested(b) }, { a.loop(b) }, { a.extended(b) }, { a.Part().outer(b) },
        { a.Part().both(b.Part()) }, { first(a) }, { mixed(a, b) }, { loops(a, b) }, { ids() },
    )
    for (test in tests) { log = ""; println("${test()} ${a.open} ${b.open} $log") }
}
