// CASE: factory
sealed interface Store {
    class Disk(val path: () -> String) : Store
    companion object
}
fun Store.Companion.Disk(dir: String, file: String) = Store.Disk { dir + "/" + file }
fun Store.Companion.Disk(path: String) = Store.Disk { path }
fun main() {
    check(Store.Disk("home", "db").path() == "home/db")
    check(Store.Disk("file").path() == "file")
    check(Store.Disk { "local" }.path() == "local")
}
// CASE: hidden delegate
open class Base {
    private val label by lazy { "base" }
    private val length get() = label.length
    fun first() = label + length
}
class Child : Base() {
    private val label by lazy { "child" }
    private val length get() = label.length
    fun second() = label + length
}
fun main() {
    val x = Child()
    check(x.first() == "base4")
    check(x.second() == "child5")
}
// CASE: nullable factory
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

object Props {
    fun <T : Any> nullable(): ReadWriteProperty<Any?, T?> = object : ReadWriteProperty<Any?, T?> {
        private var cur: T? = null
        override fun getValue(thisRef: Any?, property: KProperty<*>) = cur
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T?) { cur = value }
    }
}
class Holder {
    var name: String? by Props.nullable()
}
fun main() {
    val h = Holder()
    check(h.name == null)
    h.name = "changed"
    check(h.name == "changed")
    h.name = null
    check(h.name == null)
}
// CASE: observable
import kotlin.properties.Delegates

class Box<T : Any> {
    val changes = mutableListOf<Int>()
    var data: List<T>? by Delegates.observable(null) { _, old, new ->
        changes.add((old?.size ?: 0) + (new?.size ?: 0))
    }
}
fun main() {
    val b = Box<String>()
    b.data = listOf("a", "b")
    b.data = listOf("z")
    b.data = null
    check(b.changes == listOf(2, 3, 1))
}
// CASE: imported from an object by another name
package nested
import nested.Archive.valid as isValid
object Archive {
    fun valid(value: Int) = value > 1
}
sealed interface Format {
    data class Archive(val value: Int) : Format
    companion object {
        fun select(x: Int) = if (isValid(x)) Archive(x) else null
    }
}
fun main() {
    check(Format.select(1) == null)
    check(Format.select(2) == Format.Archive(2))
}
