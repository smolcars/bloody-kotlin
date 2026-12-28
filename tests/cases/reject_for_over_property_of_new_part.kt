// REJECT: nullable
// As reject_for_over_property_of_new_object.kt, for a part of an object that is replaced.
class Part(var items: List<Int>?)
class Holder(var part: Part) {
    fun show() {
        if (part.items != null) {
            part = Part(null)
            for (i in part.items) println(i)
        }
    }
}
fun main() = Holder(Part(listOf(1))).show()
