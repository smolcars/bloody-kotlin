// REJECT: type mismatch: inferred type is Nothing? but Any was expected
// A Java method that overrides a Kotlin one takes no null where that doesn't.
// FILE: K.kt
open class K { open fun one(a: Any) = "one"; open fun two(a: List<String>) = "two" }
// FILE: J.java
import java.util.List;
public class J extends K { public String one(Object a) { return "j"; } public String two(List<String> a) { return "j"; } }
// FILE: Main.kt
fun main() { println(J().one(null)) }
