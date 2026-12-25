// A cast that is taken back, with the jumps in it, in a method so long that jumps need four bytes.
@JvmInline value class Name(val text: String)
fun <T> same(x: T): T = x
fun show(x: Any?) = println(x)
var total = 0
inline fun eight(f: () -> Unit) { f(); f(); f(); f(); f(); f(); f(); f() }
fun long(go: Boolean) {
    show(same<Name?>(Name("a")))
    if (go) {
        eight { eight { eight { eight { total += 1 }; total += 1 } } }
    } else {
        println("no")
    }
    println(total)
}
fun main() { long(true); long(false) }
