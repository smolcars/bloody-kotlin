// REJECT: 3:42: unresolved reference: bar
// Columns count UTF-16 units. The old parser couldn't read the type arguments of `Unit`.
fun main() {
    println("é€😀" + foo); println("é" + bar)
    println(Unit<Int>)
}
