// REJECT: unresolved label: fun$1
// Functions without a label have such a name inside the compiler. Nobody can use it.
fun main() {
    val f = outer@ (fun(): Int { return@`fun$1` 1 })
    println(f() + Unit<Int>.hashCode())
}
