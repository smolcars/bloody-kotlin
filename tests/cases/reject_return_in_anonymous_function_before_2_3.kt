// REJECT: returns are prohibited in functions with expression body
// MESSAGES: -language-version 2.2
val first = fun(x: String?): String = x ?: return "no"
fun local() {
    val f = fun(x: String?): String = x ?: return "no"
    f(null)
}
