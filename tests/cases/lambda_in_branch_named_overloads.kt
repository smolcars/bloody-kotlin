class An(val s: String); class Mo; class Pa; class RS
object Rows {
  fun T(m: Mo = Mo(), im: Mo = Mo(), text: String? = null, label: String? = null, icon: Pa? = null, onClick: (() -> Unit)? = null, enabled: Boolean = true) { println("str") }
  fun T(m: Mo = Mo(), im: Mo = Mo(), text: An? = null, label: An? = null, icon: Pa? = null, onClick: (() -> Unit)? = null, enabled: Boolean = true) {
    T(text = { println("t" + this) }, icon = if (icon != null) { { println("i") } } else { null }, m = m, onClick = onClick, enabled = enabled) }
  fun T(text: RS.() -> Unit, m: Mo = Mo(), icon: (RS.() -> Unit)? = null, onClick: (() -> Unit)? = null, enabled: Boolean = true) { println("lam " + (icon != null)) }
}
fun main() { Rows.T(text = An("x"), icon = Pa()); Rows.T(text = An("x")) }
