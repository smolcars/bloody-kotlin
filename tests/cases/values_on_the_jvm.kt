// CASE: result property
import kotlin.properties.Delegates
class State {
    private var value by Delegates.observable<Result<String>?>(null) { _,_,_ -> }
    fun save(text: String) { value = Result.success(text) }
    fun read() = value?.getOrThrow()
    var plain: Result<Int>? = null
}
fun main() {
    check(State::class.java.declaredMethods.any { it.name == "setPlain" })
    val obj = State()
    obj.save("saved")
    check(obj.read() == "saved")
    obj.plain = Result.success(1)
    check(obj.plain?.getOrThrow() == 1)
}
// CASE: safe local
fun inspect(input: String?) {
    var calls = 0
    fun String.sizeWith(add: Int = 2): Int = length + add
    fun String.touch() { calls += length }
    val n = input?.sizeWith(++calls)
    check(n == (if (input == null) null else input.length + 1))
    check(input?.sizeWith() == input?.length?.plus(2))
    input?.touch()
    check(calls == if (input == null) 0 else input.length + 1)
}
fun main() {
    inspect(null)
    inspect("abc")
}
// CASE: suspend drop
import kotlin.coroutines.*

private suspend fun <T> receive(value: T): T = value
private class Job<T>(val value: T) {
    suspend fun await(): T = value
    suspend fun wide(): Long = 2L
}
private suspend fun settle(job: Job<Result<String>>?) {
    job?.await()
    job?.wide()
    check(job == null || job.await().getOrThrow() == "yes")
}

private suspend fun run(): String {
    settle(null)
    settle(Job(Result.success("yes")))
    receive(2L)
    receive(2.0)
    receive(4)
    return "ok"
}
fun main() {
    var ran = false
    val block: suspend () -> String = { run() }
    block.startCoroutine(object : Continuation<String> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) {
            check(result.getOrThrow() == "ok")
            ran = true
        }
    })
    check(ran)
}
// CASE: escaped pair
fun main() {
    val s = "x\uD834\uDD65!"
    check(s.length == 4)
    check(s[1].code == 0xD834 && s[2].code == 0xDD65)
    check(s == "x𝅥!")
    check("\uD83D\uDE03\uD83D\uDE01" == "😃😁")
    check("\\uD83D\\uDE03" == """\uD83D\uDE03""")
}
// CASE: escaped units
private fun bridge(s: String) = "\uD83C" + s + "\uDF09"
private const val head = "\uD83C"
private const val tail = "\uDF09"
private const val width = head.length
private fun choose(s: String) = when (s) {
    "\uD83C" -> 1
    "\uDF09" -> 2
    head + tail -> 3
    "a" -> 4
    else -> 0
}
fun main() {
    check(bridge("") == "\uD83C\uDF09")
    check(bridge("x")[0].code == 0xd83c)
    check(bridge("x")[2].code == 0xdf09)
    check(width == 1 && tail[0].code == 0xdf09)
    check(head + tail == "🌉")
    check(choose(head) == 1 && choose(tail) == 2)
    check(choose("🌉") == 3 && choose("a") == 4 && choose("b") == 0)
}
// CASE: literal choice
fun <T> collect(block: () -> T) = block()
fun takeLong(value: Long) = value
fun fromLong(flag: Boolean): Long {
    val count = collect {
        if (flag) runCatching { 12L }.getOrElse { -1 } else -1
    }
    return takeLong(count)
}
fun fallback(): Long {
    val n = runCatching { 10L }.getOrElse { -1 }
    return takeLong(n)
}
fun main() {
    check(fromLong(true) == 12L && fromLong(false) == -1L)
    check(fallback() == 10L)
}
// CASE: nested box
class Box<T>(val action: (T) -> Unit)
fun <T> runBlock(f: () -> T) = f()
fun accept(boxes: List<Box<String>>) = boxes.single().action("OK")
fun main() {
    var length = 0
    accept(listOf(runBlock { Box { item -> length = item.length } }))
    check(length == 2)
}
// CASE: super param
open class Holder(val content: String)
class Outer {
    val view: String? = null
    inner class Child(val view: String) : Holder(view)
}
fun main() { check(Outer().Child("ok").content == "ok") }
// CASE: safe assign
class Child { var title = "" }
class Parent(val child: Child?, val name: String)
fun copy(p: Parent?) { p?.child?.title = p.name }
fun main() {
    copy(null)
    copy(Parent(null, "unused"))
    val child = Child()
    copy(Parent(child, "ok"))
    check(child.title == "ok")
}
// CASE: lookup
class Saved {
    @Suppress("UNCHECKED_CAST")
    operator fun <T> get(key: String): T? = 42L as T
}
fun main() {
    val saved = Saved()
    val x = saved["answer"] as Long?
    check(x == 42L)
}
// CASE: early list
fun <T> compute(block: () -> T) = block()
fun count(flag: Boolean): Int {
    val result = compute {
        if (flag) return@compute emptyList()
        val items = mutableListOf<String>()
        items.add("yes")
        items
    }
    return result.size
}
fun main() { check(count(true)==0 && count(false)==1) }
// CASE: code cycle
class Service { fun enabled(code: String) = code == "en" }
class State(private val service: Service) {
    private val info = "en" to service.enabled("en")
    val enabled = info.second
}
fun main() { check(State(Service()).enabled) }
