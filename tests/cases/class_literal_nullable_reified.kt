// REJECT: Box<P & Any>
import kotlin.reflect.KClass
class Box<T>
val <T : Any> KClass<T>.box: Box<T> get() = Box()
inline fun <reified P> f(): Box<P> = P::class.box
fun main() { f<String>() }
