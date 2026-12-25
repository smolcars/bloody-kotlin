abstract class Sa { companion object { fun start(c: Int, k: Class<out Sa>, w: Boolean = true): Boolean { println("start " + k.simpleName); return true } } }
class At : Sa() { companion object { @JvmStatic fun start(c: Int, title: String): String? = if (start(c, At::class.java)) "ok $title" else null } }
fun main() { println(At.start(1, "t")) }
