// PLUGIN: compose
import androidx.compose.runtime.Composable

// The methods with `@Composable`, which only class files have: the private members of an interface, and not the lambdas that run them again.
interface A {
    @get:Composable private val atProperty: Unit get() { println(1) }
    private val atGetter: Unit @Composable get() { println(2) }
    private val String.extension: Unit @Composable get() { println(3) }
    private val value: Int @Composable get() = 4
    val open: Unit @Composable get() { println(5) }
    @Composable private fun own(k: Int = 6) { println(k) }
    @Composable fun Call() { atProperty; atGetter; "".extension; println(value); own() }
}

fun annotated(name: String): List<String> {
    val c = try { Class.forName(name) } catch (e: ClassNotFoundException) { return emptyList() }
    val file = java.io.File.createTempFile("case", ".class")
    file.writeBytes(c.getResourceAsStream(c.name + ".class")!!.readBytes())
    val out = java.io.StringWriter()
    java.util.spi.ToolProvider.findFirst("javap").get().run(java.io.PrintWriter(out), java.io.PrintWriter(out), "-v", "-p", file.path)
    file.delete()
    val found = mutableListOf<String>()
    var method = ""
    var isAbstract = false
    // Abstract methods have no body that could run again.
    for (l in out.toString().lines()) {
        if (Regex("  \\S.*\\);").matches(l)) { method = l.substringBefore("(").substringAfterLast(" "); isAbstract = " abstract " in l }
        else if (l.trim() == "androidx.compose.runtime.Composable" && !isAbstract) found.add(method)
    }
    return found.sorted()
}

fun main() { for (name in listOf("A", "A\$DefaultImpls")) println("$name ${annotated(name)}") }
// CASE: default
// CASE: disable
// OPTIONS: -jvm-default=disable
