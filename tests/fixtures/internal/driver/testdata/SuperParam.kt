open class Holder(val content: String)
class Outer {
    val view: String? = null
    inner class Child(val view: String) : Holder(view)
}
fun main() { check(Outer().Child("ok").content == "ok") }
