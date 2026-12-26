// REJECT: receiver of type Unit?
class G { fun u() {} }
fun <T : Any> T.one(x: T) = 1
fun f(g: G?) = g?.u().one(Unit)
fun main() = println(f(null))
