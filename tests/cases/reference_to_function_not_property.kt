class Use { fun execute() = println("exec") }
open class Base { fun once(e: String, block: () -> Unit) { println("once $e"); block() } }
class Vm(private val create: Use) : Base() { fun go() = once("e", ::create); private fun create() { create.execute() } }
fun main() = Vm(Use()).go()
