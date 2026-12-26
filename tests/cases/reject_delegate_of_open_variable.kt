// REJECT: cannot infer type for type parameter 'E'
// The T of id is still open when getValue is looked for. It has no members, so
// nothing says what the E of cell is.
import kotlin.reflect.KProperty
class Cell<T>(private var v: T) {
    operator fun getValue(r: Any?, p: KProperty<*>): T = v
}
fun <E> cell(v: Any): Cell<E> = Cell(v) as Cell<E>
fun <T> id(x: T): T = x

fun main() {
    val d: String by id(cell("x"))
    println(d)
}
