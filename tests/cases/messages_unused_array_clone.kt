// MESSAGES: -Xreturn-value-checker=check
// The clone of an array may stay unused, as opposed to an array itself.
fun main() {
    val names = arrayOf("a")
    names.clone()
    names.copyOf()
    intArrayOf(1).clone()
    intArrayOf(1)
    arrayOf("b").clone()
    arrayOf("b")
}
