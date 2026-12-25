import kotlin.reflect.KProperty
class Host { private val router by router { it + 1 } ; fun go() = router; fun router(f: (Int) -> Int): Lazy<Int> = lazy { f(1) } }
fun Any.model(): Lazy<String> = lazy { "m" }
class Host2 { private val model by model(); fun go() = model }
fun main() { println(Host().go()); println(Host2().go()) }
