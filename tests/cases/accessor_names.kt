// A property whose name is `is` and then anything but a small ASCII letter keeps its name for its getter.
class Door {
    var isOpen = false
    var is_open = false
    var is1 = false
    var isÄb = false
    var island = false
    var `is` = false
    var äb = false
    var _x = 0
}
fun main() {
    val names = Door::class.java.declaredMethods.map { m -> m.name.map { if (it.code < 128) "$it" else "\\u" + it.code.toString(16) }.joinToString("") }
    for (name in names.sorted()) println(name)
}
