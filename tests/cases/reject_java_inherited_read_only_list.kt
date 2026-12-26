// REJECT: 'two' overrides nothing
// A Java method that overrides a Kotlin one takes a read-only list where that does.
// FILE: K.kt
open class K { open fun one(a: Any) = "one"; open fun two(a: List<String>) = "two" }
// FILE: J.java
import java.util.List;
public class J extends K { public String one(Object a) { return "j"; } public String two(List<String> a) { return "j"; } }
// FILE: Main.kt
class U : J() { override fun two(a: MutableList<String>) = "k" }
fun main() { println((U() as K).two(listOf("a"))) }
