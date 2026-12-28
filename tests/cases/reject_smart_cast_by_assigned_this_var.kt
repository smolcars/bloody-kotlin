// A var's smart cast by an assignment isn't stable, whatever the value is.
// REJECT: String
class C {
    var d: String? = null
    init { this.d = "text"; println(take(d)) }
    fun take(s: String) = s
}
fun main() { C() }
