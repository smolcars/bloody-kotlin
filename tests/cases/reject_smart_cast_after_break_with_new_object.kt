// REJECT: nullable
// The break leaves the loop with another box than the one that was checked.
class Box(val text: String?) { operator fun plus(i: Int) = Box(null) }
fun main() {
    var b: Box? = null
    b = Box("ok")
    if (b.text != null) {
        for (i in 0..0) {
            b += i
            break
        }
        println(b.text.length)
    }
}
