fun both(checked: String, inner: Boolean, length: Int) = inner && checked.length == length
fun isShort(text: String) = text.length < 3
fun test(p: String?, q: String?, r: String?, x: String?, y: String?): Boolean {
    val missing = p == null || q == null || r == null
    // The smart cast of `x` still holds after the condition inside, which adds one of `y` to the same three.
    return (!missing ?: false) && both(x!!, (!missing ?: false) && isShort(y!!), x.length)
}
fun main() {
    check(test("p", "q", "r", "long", "y"))
    check(!test("p", "q", "r", "long", "long"))
    check(!test("p", null, "r", null, null))
}
