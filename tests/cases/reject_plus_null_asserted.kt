// REJECT: ambiguity
// null!! fits every plus of an Int.
fun main() {
    var x = 1
    x += null!!
    println(x)
}
