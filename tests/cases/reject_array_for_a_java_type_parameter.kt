// Only an array that Java declares can be an array of subtypes, not one that stands for a type parameter.
// REJECT: return type of 'call'
import java.util.concurrent.Callable
class K : Callable<Array<Any>> { override fun call(): Array<out Any> = arrayOf("a") }
fun main() { val c: Callable<Array<Any>> = K(); c.call()[0] = 1 }
