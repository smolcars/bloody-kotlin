// A private constructor is visible in its class and every class nested in
// it, also in their constructors' headers.
class Node private constructor(val text: String, val depth: Int = 5) {
    constructor(any: Any) : this("any $any")
    constructor(a: Long, b: Long) : this(Node("two").text, (a + b).toInt())

    class Builder(var node: Node) {
        constructor(condition: Long) : this(Node("condition $condition"))
        constructor() : this(Node(depth = 1, text = "named"))
    }

    class Default(val node: Node = Node("default"), val make: (String, Int) -> Node = ::Node)
    open class Holder(val node: Node)
    class Super : Holder(Node("super"))
    class Second : Holder { constructor() : super(Node("second")) }
    object Single : Holder(Node("object"))
    enum class Kind(val node: Node) { LEAF(Node("entry")) }
    inner class Inner(val node: Node) { constructor() : this(Node("inner of $text")) }
    class Lazily(l: Lazy<Node> = lazy { Node("lambda") }) { val node by l }
    class Outer { class Deep(val node: Node) { constructor() : this(Node("deep")) } }
}

class Box<T> private constructor(val value: T) {
    class Builder<T>(val box: Box<T>) { constructor(value: T) : this(Box(value)) }
}

// Outside, only the public one is.
class Other(val node: Node = Node("text"))

fun main() {
    val nodes = listOf(
        Node.Builder(3L).node, Node.Builder().node, Node.Default().node, Node.Default().make("made", 2), Node.Super().node,
        Node.Second().node, Node.Single.node, Node.Kind.LEAF.node, Node(1L, 2L).Inner().node, Node(1L, 2L),
        Node.Lazily().node, Node.Outer.Deep().node, Other().node,
    )
    for (n in nodes) println("${n.text}, ${n.depth}")
    println(Box.Builder("boxed").box.value)
}
