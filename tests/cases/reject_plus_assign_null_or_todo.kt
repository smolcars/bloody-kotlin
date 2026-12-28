// REJECT: ambiguity
fun main() {
    var x = 1
    x += (null ?: TODO())
}
