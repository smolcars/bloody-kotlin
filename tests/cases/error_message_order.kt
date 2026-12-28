// error() creates its exception before it evaluates the message, but for a message that can't be evaluated then: it comes first, in a local.
inline fun same(f: () -> String): String = f()
inline fun plain(x: String): String = "$x!"
inline val String.twice: String get() = this + this
suspend fun later(): String = "l"
fun constant(): Nothing = error("constant")
fun template(x: Int): Nothing = error("a $x b")
fun branch(x: Boolean): Nothing = error(if (x) "a" else "b")
fun elvis(x: String?): Int { error(x ?: return 1) }
fun call(x: List<Int>): Nothing = error(x.toString())
suspend fun suspended(x: String): Int { later(); error("a $x") }
fun tried(x: String): Nothing = error(try { x.toInt() } catch (e: NumberFormatException) { "no" })
fun triedInTemplate(x: String): Nothing = error("a ${try { x.toInt() } catch (e: NumberFormatException) { 0 }}")
fun inlined(x: String): Nothing = error(same { x })
fun left(x: List<String?>): Int { for (y in x) error(y ?: break); return 2 }
fun chosen(x: Int): Nothing = error(when (x) { 1 -> "a"; 2 -> "b"; else -> "c" })
suspend fun suspending(): Nothing = error(later())
fun ownFunction(x: String): Nothing = error(plain(x))
fun ownProperty(x: String): Nothing = error("a ${x.twice}")
fun libraryFunction(x: String): Nothing = error(x.reversed())

fun main() {
    val file = java.io.File.createTempFile("case", ".class")
    file.writeBytes(Class.forName("MainKt").let { it.getResourceAsStream(it.name + ".class") }!!.readBytes())
    val out = java.io.StringWriter()
    java.util.spi.ToolProvider.findFirst("javap").get().run(java.io.PrintWriter(out), java.io.PrintWriter(out), "-c", "-p", file.path)
    file.delete()
    for (f in out.toString().split("\n\n")) {
        val name = Regex("(\\w+)\\(.*\\);").find(f)?.groupValues?.get(1) ?: continue
        if (name == "main" || name == "same" || name == "plain" || name == "getTwice" || name == "later") continue
        val code = f.lines().map { it.substringAfter(": ").replace(Regex("(load|store)[_ ]+"), "$1 ") }
        val new = code.indexOfFirst { it.startsWith("new ") && it.endsWith("class java/lang/IllegalStateException") }
        println("$name: " + if (code[new - 1].startsWith("astore") && code[new + 2] == code[new - 1].replace("store", "load")) "message first" else "exception first")
        if (name == "constant" || name == "template")
            println(code.map { it.replace(Regex("\\s+#\\d+(, +\\d+)?\\s+//"), "") }.filter { Regex("new .*|dup|ldc.*|.load.*|.store.*|.*(append|<init>).*|athrow").matches(it) })
    }
}
