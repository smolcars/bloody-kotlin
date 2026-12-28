// The argument of error() has a try, a loop or a null from Java.
fun num(s: String): Int = error(try { s.toInt() } catch (e: NumberFormatException) { "bad ${e.message}" })
fun added(s: String): Int = 1 + (if (s == "") 5 else error(try { s.toInt() } finally { println("finally") }))
fun looped(s: String): Int = s.length + (if (s == "") 1 else error(run { var n = 0L; for (c in s) n += c.code; while (n > 100) n /= 2; n }))
fun java(s: String): Int = error(System.getProperty("no such property $s"))
fun never(s: String): Int { val n = 1 + (if (s == "x") error(return -1) else 2); return n + (if (s == "") 1 else error(error("in"))) }
fun kinds(s: String): Any = when (s) { "12" -> error(5); "x" -> error('c'); else -> error(Unit) }
fun smart(s: String): Any { val t = s.takeIf { it != "x" }; if (t != null) error(t); return "null" }
inline fun fail(message: () -> Any): Nothing = error(message())
fun inlined(s: String): Any = listOf(s, fail { try { s.toInt() } catch (e: NumberFormatException) { "inlined" } })

fun main() {
    for (f in listOf<(String) -> Any>(::num, ::added, ::looped, ::java, ::never, ::kinds, ::smart, ::inlined))
        for (s in listOf("12", "x", "")) println(try { f(s) } catch (e: Throwable) { "${e.javaClass.name} ${e.message}" })
}
