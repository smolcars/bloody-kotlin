// REJECT: inferred type is Number but Int was expected
// Code of a local class that is before a field doesn't know the type that the field leaves out. The call around tries `show` with two functions.
class Log { fun show(s: String) = -1 }
fun Log.show(n: Int) = n + 1
fun start() = Log().show(object {
    fun x(n: Int): Int = value
    val value: Number
        field = 3
}.x(0))
fun main() = println(start())
