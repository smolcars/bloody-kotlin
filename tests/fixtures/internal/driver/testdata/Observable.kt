import kotlin.properties.Delegates

class Box<T : Any> {
    val changes = mutableListOf<Int>()
    var data: List<T>? by Delegates.observable(null) { _, old, new ->
        changes.add((old?.size ?: 0) + (new?.size ?: 0))
    }
}
fun main() {
    val b = Box<String>()
    b.data = listOf("a", "b")
    b.data = listOf("z")
    b.data = null
    check(b.changes == listOf(2, 3, 1))
}
