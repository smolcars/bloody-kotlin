// REJECT: overload resolution ambiguity
// Both make a property `url`, which the read means as that of `R` is hidden.
// FILE: J.java
public class J extends R { public String getUrl() { return "java"; } public String getURL() { return "other"; } }
// FILE: Main.kt
open class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) open var url: String = "hidden" }
fun main() { println(J().url) }
