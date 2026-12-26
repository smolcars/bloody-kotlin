// REJECT: suspend function types can't be used in 'typeOf'
// A suspend function type reaches typeOf in a property's getter.
import kotlin.reflect.typeOf
inline val <reified T> List<T>.type get() = typeOf<T>()
fun main() { println(listOf<suspend () -> Unit>().type) }
