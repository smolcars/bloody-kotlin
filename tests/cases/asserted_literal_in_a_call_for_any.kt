// Where an Any is expected of the call, the 1 in a nested branch is an Int, and else a Long.
fun <T> id(x: T): T = x

fun show(x: Any?) = println("$x ${x?.javaClass}")

fun main() {
    val l = 5L
    for (c in listOf(true, false)) {
        val a: Any? = run { (if (c) null else 1!!) ?: l }
        show(a)
        val b: List<Number?> = listOf((if (c) null else 1!!) ?: l)
        show(b[0])
        val m = HashMap<String, Any>()
        m["a"] = (if (c) null else 1!!) ?: l
        show(m["a"])
        val d: Any = l.let { x -> if (c) x else (if (!c) 1!! else return) }
        show(d)
        val e: Any? = id(if (c) 1!! else l)
        show(e)
    }
}
