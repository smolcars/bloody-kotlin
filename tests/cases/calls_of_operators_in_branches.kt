// A bracket call, a prefix operator or an arithmetic one whose type only the other branch tells, as `savedStateHandle[KEY] ?: PageTitle(…)` in apps.
class Title(val text: String)

class Handle(private vararg val values: Pair<String, Any?>) {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(key: String): T? = values.toMap()[key] as T?
    operator fun <T> get(key: String, or: T): T = get<T>(key) ?: or
}

class Holder(val handle: Handle)

@Suppress("UNCHECKED_CAST")
class Source(private val value: Any?) {
    operator fun <T> unaryMinus(): T? = value as T?
    operator fun <T> not(): T? = value as T?
    operator fun <T> plus(other: Int): T? = value as T?
    operator fun <T> times(other: T): T? = value as T? ?: other
    operator fun <T> rangeTo(end: Int): T? = value as T?
    infix fun <T> or(other: Int): T? = value as T?
    operator fun <T> invoke(): T? = value as T?
}

fun text() = "text"
fun number(): Long = 7
fun <T> same(x: T): T = x
fun title(handle: Handle) = handle["title"] ?: Title("none")
fun length(handle: Handle) = (handle["a"] ?: text()).length

fun main() {
    val handle = Handle("a" to "A", "title" to Title("T"), "list" to listOf(1, 2))
    println(title(handle).text + title(Handle()).text + length(handle) + length(Handle()))
    val list = handle["list"] ?: listOf(3)
    println(list.sum() + (handle["none"] ?: listOf(3)).sum())
    for (b in listOf(true, false)) {
        val chosen = if (b) handle["a"] else text()
        println(chosen?.length)
        val other = when { b -> number(); else -> handle["none"] }
        println(other?.plus(1))
        val tried = try { handle["a"] } catch (e: ClassCastException) { text() }
        println(tried?.uppercase())
        val inner = (if (b) handle["none"] else null) ?: handle["a"] ?: text()
        println(inner.length)
    }
    val holder: Holder? = Holder(handle)
    println((holder?.handle["none"] ?: text()).length)
    println((handle[same("none")] ?: text()).length)
    println((handle["a"] ?: handle["none"] ?: text()).length)
    println(handle["none", 5] + (handle["none", null] ?: number()))
    val empty = Source(null)
    val full = Source("full")
    println((-empty ?: text()).length + (-full ?: text()).length)
    println((!empty ?: text()).length + (!full ?: text()).length)
    println((empty + 1 ?: number()) + 1)
    println((full + 1 ?: text()).length)
    println((empty * "x" ?: text()).length)
    println((empty..1 ?: text()).length + (full..1 ?: text()).length)
    println((empty or 1 ?: text()).length + (empty() ?: text()).length)
    println(same(handle["none"] ?: text()).length)
    println(run { handle["none"] ?: Title("run") }.text)
    val sums = mapOf("a" to 1)
    println((sums["b"] ?: number()).toString() + (sums["a"] ?: same(2)) + (if (sums.isEmpty()) sums["a"]!! + 1 else same(3)))
}
