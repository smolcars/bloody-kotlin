// REJECT: nullable
// The new object's property may be null, though the old one's wasn't.
class Holder(var items: List<Int>?)
fun main() {
    var h = Holder(listOf(1))
    if (h.items != null) {
        h = Holder(null)
        for (i in h.items) println(i)
    }
}
