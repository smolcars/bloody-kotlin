// FILE: J.java
public class J {
    @SuppressWarnings("unchecked") public static <T> T other() { return (T) new Object(); }
    public static <T> T nil() { return null; }
}
// FILE: Main.kt
@Suppress("UNCHECKED_CAST") fun <T> give(): T? = Any() as T

fun returned(n: Int) {
    when (n) { 1 -> { println("one"); J.other() }; 2 -> return }
    println("after")
}
fun thrown(n: Int): Any? = when (n) { 1 -> J.nil(); else -> throw IllegalStateException() }
fun everyBranch(n: Int) { when (n) { 1 -> J.other(); else -> return } }
fun besideNull(n: Int) { if (n == 1) J.other() else null }
val last: () -> Unit = { try { J.other() } catch (e: IllegalStateException) { throw e } }

fun main() {
    returned(1)
    returned(2)
    last()
    give<Nothing>()
    J.other<Nothing?>()
    for (f in listOf<() -> Any?>({ thrown(1) }, { everyBranch(1) }, { besideNull(1) }, { val x: Any? = give<Nothing>(); x }))
        println(runCatching(f).exceptionOrNull()?.javaClass)
    // Used, it is: but a comparison looks at the value before its cast.
    for (f in listOf<() -> Any?>({ give<Nothing>() ?: "a" }, { J.other<Nothing?>() ?: "a" }, { give<Nothing>()?.toString() }, { give<Nothing>() == null }, { J.other<Nothing?>() == null }, { give<Nothing>() == "a" }, { J.nil<Nothing?>() == null }))
        println(runCatching(f).fold({ it }, { it.javaClass }))
}
