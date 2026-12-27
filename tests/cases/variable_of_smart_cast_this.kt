open class Node(val next: Node?)
class Wrapper(val inner: Node?) : Node(inner)

val Node?.unwrapped: Int?
    get() {
        if (this == null) return null
        var carry = this
        if (carry is Wrapper) carry = carry.inner
        return if (carry == null) 0 else 1
    }

fun Any?.describe(): String {
    if (this !is String) return "other"
    var text = this
    val size = text.length
    text = null
    return "$size $text"
}

fun parameter(value: Node?): Int {
    if (value == null) return -1
    var carry = value
    val first = carry.next
    carry = first
    return if (carry == null) 0 else 1
}

fun fixed(value: Node?): Node? {
    if (value == null) return null
    val same = value
    return same.next
}

fun main() {
    println(null.unwrapped)
    println(Node(null).unwrapped)
    println(Wrapper(null).unwrapped)
    println(Wrapper(Node(null)).unwrapped)
    println("abc".describe())
    println(1.describe())
    println(parameter(Node(null)))
    println(parameter(Node(Node(null))))
    println(fixed(Node(null)))
}
