// REJECT: unresolved reference: getName
// A Java getter that overrides an abstract Kotlin property is only the property.
// FILE: Named.java
public class Named implements HasName { public String getName() { return "n"; } }
// FILE: Main.kt
interface HasName { val name: CharSequence }
fun main() { println(Named().getName()) }
