import java.io.File

class Box { val own = 1; fun size(n: Int) = n + 1 }

fun a(x: Int) = x
fun ov(i: Int): String = "int $i"
fun ov(s: String): String = "text $s"
fun takeInt(i: Int): String = "takes $i"
fun <K> id(x: K): K = x
fun <T> two(x: T, y: T): List<T> = listOf(x, y)
fun <A, B> pr(x: A, y: B): Pair<A, B> = Pair(x, y)

fun main() {
    for (f in two(id(::ov), id(::takeInt))) println(f(1))
    for (f in two(id(::takeInt), id(::ov))) println(f(2))
    for (f in two(id(id(::ov)), ::takeInt)) println(f(3))
    println(pr("d", id(File::isDirectory)).second(File("/")))
    println(pr("a", id(::a)).second(4))
    println(pr(id(::a), id(Box::own)).let { (f, p) -> f(5) + p.get(Box()) })
    for ((name, f) in listOf("dir" to File::isDirectory, "file" to File::isFile, "hidden" to id(File::isHidden))) println("$name ${f(File("/"))}")
    println(mapOf("own" to Box::own, "other" to id(Box::own)).map { (k, p) -> "$k ${p.name} ${p.get(Box())}" })
    println(pr(1, if (id(true)) id(::a) else ::a).second(6))
    println(listOf(id(Box::size), Box::size).map { it(Box(), 7) })
}
