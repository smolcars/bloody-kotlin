// REJECT: 4:32: unresolved label: fun$1
// Functions without a label have a name of their own inside the compiler. Nobody can use it.
fun main() {
    val f = outer@ (fun(): Int { return 1 })
    val g = fun(): Int { return@`fun$1` 2 }
    println(f() + g())
    println(Unit<Int>)
}
