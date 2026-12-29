// The class of a value whose type is `Unit`, which other code doesn't read.
fun <T, R> on(x: T, f: (T) -> R): R = f(x)
fun ofParameter(x: Unit) = x::class
fun ofJava(x: Unit) = x::class.java.name
fun main() {
    println(ofParameter(Unit) == Unit::class)
    println(ofJava(Unit))
    println(on(Unit) { it::class.java.name })
    val saved: Unit? = Unit
    println(saved?.let { it::class.java.name })
    println(println("once")::class.java.name)
}
