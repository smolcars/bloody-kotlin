// REJECT: smart cast to 'MutableList<Int>' is impossible
// += counts as an assignment in a nested class, even if it calls plusAssign.
fun main() {
    var l: MutableList<Int>? = null
    l = mutableListOf()
    val o = object { fun add() { l += 1 } }
    o.add()
    println(l.size)
}
