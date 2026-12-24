interface Listener { fun finish(): Int }
fun length(text: String) = text.length
class Screen(private val text: String?) {
    fun listener(): Listener? {
        if (text == null) return null
        return Unit.run {
            object : Listener {
                override fun finish(): Int = length(text)
            }
        }
    }
}
fun main() {
    check(Screen(null).listener() == null)
    check(Screen("abc").listener()!!.finish() == 3)
}
