// A builder's call at the end of a lambda knows what is expected of the lambda's result, so that no null gets into a list of strings.
// CASE: checks for null in the lambda of the builder
import java.io.Closeable
class Cur : Closeable { override fun close() {} }
fun Cur.used(k: String): List<String> = use { c -> buildList { add(System.getProperty(k)) } }
fun Cur.usedMap(k: String): Map<String, String> = use { c -> buildMap { put("a", System.getProperty(k)) } }
fun Cur.returned(k: String): List<String> { return use { buildList { add(System.getProperty(k)) } } }
fun Cur.loop(k: String): List<String> = use { c -> val i = 1; buildList { while (size < i) add(System.getProperty(k)) } }
fun <T, R> T.with1(f: (T) -> R): R = f(this)
fun <E> list(l: () -> List<E>): List<E> = l()
fun <E> two(e: E, l: () -> List<E>): List<E> = l()
fun own(k: String): List<String> = k.with1 { buildList { add(System.getProperty(it)) } }
fun element(k: String): List<String> = list { buildList { add(System.getProperty(k)) } }
fun wider(k: String): List<Any> = two("s") { buildList { add(System.getProperty(k)) } }
fun nested(k: String): Set<String> = run { run { buildSet { add(System.getProperty(k)) } } }
fun inLet(k: String): List<String> = k.let { x -> x.let { y -> buildList { add(System.getProperty(y)) } } }
fun branch(k: String): List<String> = run { if (k == "no") buildList { add(System.getProperty(k)) } else emptyList() }
fun right(k: String, n: List<String>?): List<String> = run { n ?: buildList { add(System.getProperty(k)) } }
fun tried(k: String): List<String> = run { try { buildList { add(System.getProperty(k)) } } finally { print("") } }
fun chosen(k: String, b: Int): List<String> = run { when (b) { 1 -> emptyList(); else -> run { buildList { add(System.getProperty(k)) } } } }
fun maybe(k: String): List<String>? = k.let { buildList { add(System.getProperty(it)) } }
fun safe(k: String): List<String>? = k.takeIf { true }?.let { buildList { add(System.getProperty(it)) } }
fun more(k: String): Collection<String> = k.let { buildList { add(System.getProperty(it)) } }
fun jump(k: String): List<String> = run { if (k == "no") return@run buildList { add(System.getProperty(k)) }; emptyList() }
fun later(k: String): Sequence<String> = run { sequence { yield(System.getProperty(k)) } }
fun inner(k: String): Map<String, List<String>> = run { buildMap { put("a", buildList { add(System.getProperty(k)) }) } }
fun mapped(k: String): List<List<String>> = listOf(1).map { buildList { add(System.getProperty(k)) } }
fun caught(k: String): Result<List<String>> = runCatching { buildList { add(System.getProperty(k)) } }
// What is before a `!!` or a `?:` can be null.
fun <E> last(f: MutableList<E>.() -> Unit): E = ArrayList<E>().apply(f).last()
fun <E> first(f: MutableList<E>.() -> Unit): E = ArrayList<E>().apply(f).first()
inline fun <reified E> type(f: MutableList<E>.() -> Unit): E { println(kotlin.reflect.typeOf<E>().toString().substringAfterLast('.')); return ArrayList<E>().apply(f).first() }
fun left(k: String): String = run { last { add(System.getProperty(k)) } ?: "z" }
fun number(k: String): Int = run { last { add(Integer.getInteger(k)) } ?: 7 }
fun sure(k: String): String = run { first { add("a"); add(System.getProperty(k)) }!! }
fun innerLeft(k: String): String = run { run { last { add(System.getProperty(k)) } } ?: "z" }
fun listLeft(k: String): String = run { list { listOf(last { add(System.getProperty(k)) } ?: "z") }.first() }
fun jumpLeft(k: String): String = run { if (k == "no") return@run last { add(System.getProperty(k)) } ?: "z"; "y" }
fun triedLeft(k: String): String = run { try { last { add(System.getProperty(k)) } } finally { print("") } ?: "z" }
fun thrown(k: String): String = run { last { add(System.getProperty(k)) } ?: throw IllegalStateException() }
fun types(): String { val r: CharSequence = run { type { add("a") }!! }; val s: CharSequence = run { type { add("b") } ?: "z" }; val t: CharSequence = run { type { add("c") } }; return "$r$s$t" }
// Nothing says there that it holds no null.
fun untold(k: String) = run { buildList { add(System.getProperty(k)) } }
fun any(k: String): Any = run { buildList { add(System.getProperty(k)) } }
fun passed(k: String): List<String> = run { buildList { add(System.getProperty(k)) }.also { print("") } }
fun t(n: String, f: () -> Any?) { println(n + " " + try { f().toString() } catch (e: Throwable) { e.javaClass.name }) }
fun main() {
    val c = Cur()
    t("used") { c.used("no") }; t("usedMap") { c.usedMap("no") }; t("returned") { c.returned("no") }; t("loop") { c.loop("no") }
    t("own") { own("no") }; t("element") { element("no") }; t("wider") { wider("no") }; t("nested") { nested("no") }; t("inLet") { inLet("no") }
    t("branch") { branch("no") }; t("right") { right("no", null) }; t("tried") { tried("no") }; t("chosen") { chosen("no", 2) }
    t("maybe") { maybe("no") }; t("safe") { safe("no") }; t("more") { more("no") }; t("jump") { jump("no") }; t("later") { later("no").toList() }
    t("inner") { inner("no") }; t("mapped") { mapped("no") }; t("caught") { caught("no").isFailure }
    t("left") { left("no") }; t("number") { number("no") }; t("sure") { sure("no") }; t("innerLeft") { innerLeft("no") }; t("listLeft") { listLeft("no") }
    t("jumpLeft") { jumpLeft("no") }; t("triedLeft") { triedLeft("no") }; t("thrown") { thrown("no") }; t("types") { types() }
    t("untold") { untold("no") }; t("any") { any("no") }; t("passed") { passed("no") }
    println(c.used("java.vm.specification.name") + c.loop("java.vm.specification.name") + nested("java.vm.specification.name"))
}
