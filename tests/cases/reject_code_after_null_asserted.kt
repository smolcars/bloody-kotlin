// REJECT: return
// null!! is an Int here, so the end of the function is reached.
fun f(): Int {
    val x: Int = null!!
}
fun main() { println(f()) }
