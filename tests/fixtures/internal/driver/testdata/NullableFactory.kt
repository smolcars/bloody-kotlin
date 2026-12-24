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
