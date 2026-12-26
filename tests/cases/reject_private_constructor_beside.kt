// REJECT: private
// A class nested beside another doesn't see its private constructor.
class Outer {
    class Node private constructor(val text: String)
    class Builder(val node: Node) {
        constructor() : this(Node("text"))
    }
}
