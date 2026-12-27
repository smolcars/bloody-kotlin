// REJECT: 3:42: unresolved reference: bar
// Columns count UTF-16 units. The type arguments of `Unit` make the compiler read the file with its second parser.
fun main() {
    println("é€😀" + foo); println("é" + bar)
    println(Unit<Int>)
}
