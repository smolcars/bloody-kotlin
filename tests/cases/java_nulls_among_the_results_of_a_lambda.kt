// A Java null beside a String: kotlinc checks it in the lambda, but not among the arguments of a call.
fun <T> lab(f: () -> T): T = f()
fun <T> id(x: T): T = x
fun <T> two(a: T, b: T): T = a
fun <T> before(f: () -> T, b: T): T = f()
fun <T> after(b: T, f: () -> T): T = f()
fun <T> both(a: () -> T, f: () -> T): T = f()

fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: NullPointerException) { "refused" })

fun main() {
    val c = id(true)
    t("a") { val f: String = lab { if (c) return@lab System.getProperty("nope"); "a" }; f }
    t("b") { val f: String = lab { if (c) System.getProperty("nope") else "a" }; f }
    t("c") { val f = lab { if (c) return@lab System.getProperty("nope"); "a" }; f }
    t("d") { val f: String = lab { return@lab System.getProperty("nope") }; f }
    t("e") { val f: String = lab { System.getProperty("nope") }; f }
    t("f") { val f: String = lab { if (!c) return@lab "a"; System.getProperty("nope") }; f }
    t("g") { val f: String = lab { if (c) return@lab id(System.getProperty("nope")); "a" }; f }
    t("h") { val f: Any = lab { if (c) return@lab System.getProperty("nope"); "a" }; f }
    t("i") { val f: String? = lab { if (c) return@lab System.getProperty("nope"); "a" }; f }
    t("j") { val f: String = two(System.getProperty("nope"), "a"); f }
    t("k") { val f: String = before({ System.getProperty("nope") }, "a"); f }
    t("l") { val f: String = after("a") { System.getProperty("nope") }; f }
    t("m") { val f: String = both({ "a" }) { System.getProperty("nope") }; f }
    t("n") { val f: String = after("a") { if (c) System.getProperty("nope") else "b" }; f }
    t("o") { val f = after("a") { System.getProperty("nope") }; f }
    t("p") { listOf("a").fold("") { a, b -> System.getProperty("nope") } }
}
