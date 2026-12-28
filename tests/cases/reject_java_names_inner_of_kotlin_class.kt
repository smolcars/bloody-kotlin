// REJECT: type mismatch: inferred type is Int but String! was expected
// FILE: Outer.kt
open class Outer<A>(var value: A) {
    inner class Inner { fun put(a: A) { value = a } }
}
class Sub : Outer<String>("text")
// FILE: Names.java
public class Names { public static Sub.Inner of(Sub sub) { return sub.new Inner(); } }
// FILE: Main.kt
fun main() {
    val sub = Sub()
    // Ours took anything, and value.length threw then.
    Names.of(sub).put(1)
    println(sub.value.length)
}
