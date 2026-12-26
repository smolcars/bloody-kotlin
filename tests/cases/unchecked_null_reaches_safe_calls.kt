// A null an unchecked cast let through is still found by the null-safe operators.
sealed interface N { val v: String? get() = "d"; class A(override val v: String) : N; class U : N }
@Suppress("UNCHECKED_CAST") fun <T> un(): T = null as T
fun bad(): N = un()
fun badS(): String = un()
fun badI(): List<Int> = un()
suspend fun badSus(): N = un()
class H(val h: N)
fun N.g() = this?.v
fun t(n: String, f: () -> Any?) = println(n + " " + try { f() } catch (e: Throwable) { e.javaClass.simpleName })
fun main() {
    t("a") { bad()?.v }
    t("b") { val n = bad(); n?.v }
    t("c") { var n: N? = N.A("x"); n = bad(); n?.v }
    t("d") { var n: N? = N.A("x"); if (n is N.A) n = bad(); n?.v }
    t("e") { var n: N? = N.A("x"); val u = n is N.U; if (!u) { n = bad() }; when (u) { false -> n?.v; else -> n?.v } }
    t("f") { val n = bad(); n ?: "elvis" }
    t("g") { bad() ?: "elvis" }
    t("h") { val n = bad(); if (n == null) "null" else "not" }
    t("i") { val n = bad(); n!!; "ok" }
    t("j") { val n = bad(); n is N }
    t("k") { val n = bad(); n as N; "cast" }
    t("l") { val n = bad(); n?.let { it.v } }
    t("m") { val s = badS(); s?.length }
    t("n") { val s = badS(); s ?: "e" }
    t("o") { var s: String? = "x"; s = badS(); s?.length ?: -1 }
    t("p") { val l = badI(); l?.size }
    t("q") { val n = bad(); n?.v?.length }
    t("r") { val n: N? = bad(); n?.v }
    t("s") { val n = bad(); (n as? N.A)?.v }
    t("u") { val n = bad(); when (n) { null -> "null"; is N.A -> "A"; else -> "else" } }
    t("v") { val n: Any = bad(); if (n is String) 1 else n?.toString() }
    t("w") { val n = bad(); n != null }
    t("x") { val n = bad(); n?.equals(3) }
    t("y") { val n = bad(); n === null }
    t("z") { with(bad()) { this?.v } }
    t("A") { bad().g() }
    t("B") { val s = badS(); s.isNullOrEmpty() }
    t("C") { val s: CharSequence? = badS(); s?.length }
    t("D") { val s = badS(); "$s" + s }
    t("E") { val n = bad(); val m = n ?: return@t "ret"; m }
    t("F") { val n: N? = bad(); if (n != null) "nn" else "null" }
    t("G") { lateinit var n: N; n = bad(); n?.v }
}
