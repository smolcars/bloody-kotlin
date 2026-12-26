// REJECT: does not implement abstract member 'writable'
// A Java superclass that doesn't extend the Kotlin interface doesn't implement its property with a getter.
// FILE: Hp.java
public abstract class Hp { public Long getWritable() { return 5L; } }
// FILE: Main.kt
interface Sup { val writable: Number }
class K : Hp(), Sup
fun main() { val s: Sup = K(); println(s.writable) }
