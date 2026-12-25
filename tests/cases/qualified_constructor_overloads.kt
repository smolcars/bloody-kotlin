// FILE: Col.kt
package p.q
class Col(val value: String)
fun Col(c: Int): Col = Col("int $c")
@JvmInline value class V(val value: ULong)
fun V(c: Int): V = V(c.toULong())
fun V(c: Long): V = V(c.toULong())
// FILE: Main.kt
object O {
    class In(val v: String)
    fun In(c: Int) = In("fun $c")
}
fun main() {
    println(p.q.Col("5").value); println(p.q.Col(3).value)
    println(p.q.V(5L.toULong())); println(p.q.V(7uL)); println(p.q.V(3)); println(p.q.V(3L))
    println(O.In(3).v); println(O.In("s").v)
}
