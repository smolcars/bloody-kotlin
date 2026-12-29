class Sink<in T>(x: T) { fun put(x: T) = println(x) }
fun <T> consume(use: (T) -> Unit, make: () -> T) { use(make()) }
fun <T> traced(x: T, log: (T) -> Unit): T { log(x); return x }
fun g1() = consume({ x: Long? -> println(x) }) { traced(1) { println(it) } }
fun g2() = consume({ x: Sink<Any> -> x.put(2) }) { traced(Sink("a")) { println("made") } }
fun g3() = consume({ x: Sink<Any> -> x.put(2) }) { return@consume Sink("a") }
fun g4() = consume({ x: List<Long?> -> println(x) }) { run { return@run listOf(1) } }
fun g5(): Long? = traced(1) { println(it) }
fun g7(isOn: Boolean) = consume({ x: ULong? -> println(x) }) { if (isOn) return@consume traced(1u) { println(it) }; null }
fun g8() = consume({ x: List<ULong?> -> println(x) }) { traced(listOf(1u)) { println("list") } }
fun g9() = consume({ x: Array<Any> -> println(x.size) }) { return@consume arrayOf("a") }
fun g10(isOn: Boolean): Any? { if (isOn) consume({ x: Sink<Any> -> x.put(3) }) { traced(Sink("a")) { println("sink") } }; return traced(1) { println(it) } }
fun g11(isOn: Boolean): Long? = if (isOn) traced(1) { println(it) } else null
fun main() { g1(); g2(); g3(); g4(); println(g5()); g7(true); g8(); g9(); println(g10(true)); println(g11(true)) }
