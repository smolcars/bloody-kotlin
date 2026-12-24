class Insets(val value: Int)
class Adapter(val insets: Insets) {
    fun current(): Int = insets.value
}
object Device
fun Device.Insets(adapter: Adapter): String = Insets(adapter.current()).value.toString()
fun main() { check(Device.Insets(Adapter(Insets(3))) == "3") }
