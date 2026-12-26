// An annotation with an argument on a call whose type parameters the others infer.
fun <T> make(x: Any): T = x as T
fun <T> cast(x: Any, c: Class<T>): T = c.cast(x)
fun <T> none(): List<T> = listOf()
fun <T> second(a: T, b: T): T = b
fun <R> call(f: () -> R): R = f()

fun branches(b: Boolean, n: Int) {
    val a = if (b) cast("a", String::class.java) else { @Suppress("X") make("else") }
    val c = if (b) { @Suppress("X") cast("c", String::class.java) } else @Suppress("X") make("bare")
    val d = when (n) { 1 -> { @Suppress("X") make("one") } 2 -> { @Suppress("X") (make("two")) } else -> "three" }
    val e = try { @Suppress("X") make("try") } catch (e: Exception) { "catch" }
    val f = if (b) listOf("f") else { println("first"); @Suppress("X") none() }
    println("$a ${a.length} $c ${c.length} $d ${d.length} $e ${e.length} $f ${f.firstOrNull()?.length}")
}

fun others(b: Boolean) {
    val a = second(listOf("a"), @Suppress("X") none())
    val c = call { if (b) return@call listOf("c"); @Suppress("X") none() }
    val d = "d".takeIf { b } ?: @Suppress("X") make("elvis")
    for (i in @Suppress("X") 1..2) print(i)
    println(" ${a.firstOrNull()?.length} ${c.firstOrNull()?.length} ${d.length} ${2 in @Suppress("X") 1..2}")
}

fun main() {
    branches(true, 1)
    branches(false, 2)
    branches(false, 3)
    others(true)
    others(false)
}
