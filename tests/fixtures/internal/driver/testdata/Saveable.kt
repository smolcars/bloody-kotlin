import kotlin.reflect.KProperty
class Saver<T>
class Cell<T>(var data: T) {
    operator fun getValue(receiver: Any?, key: KProperty<*>) = data
    operator fun setValue(receiver: Any?, key: KProperty<*>, value: T) { data = value }
}
fun <T> cell(value: T) = Cell(value)
fun <T> save(vararg inputs: Any?, stateSaver: Saver<T>, init: () -> Cell<T>): Cell<T> = init()
sealed interface Tab { class Mail: Tab; object Home: Tab }
val textSaver = Saver<String?>()
val tabSaver = Saver<Tab>()
fun main() {
    var text by save(stateSaver = textSaver) { cell(null) }
    text = "abc"
    check(text == "abc")
    var tab: Tab by save(stateSaver = tabSaver) { cell(Tab.Mail()) }
    tab = Tab.Home
    check(tab == Tab.Home)
}
