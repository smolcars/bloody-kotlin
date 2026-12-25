class Use { fun execute() = println("exec") }
open class Base { fun once(e: String, block: () -> Unit) { println("once $e"); block() }; fun <T> pick(f: () -> T): T = f() }
val top: String = "topprop"
fun top() = println("topfun")
fun str(f: () -> String) = println(f())
fun any(f: Any) = println(f is kotlin.reflect.KProperty<*>)
class Vm(private val create: Use, val name: String) : Base() {
  fun go() { once("e", ::create); once("m", this::create); once("t", ::top); str(::name); str(this::name); str(::top); val r: () -> Unit = ::create; r(); val s: () -> Use = ::create; s().execute(); listOf(1).forEach(::item); map(::item); }
  private fun create() { create.execute() }
  fun name(): Int = 7
  val item: (Int) -> Unit = { println("propitem $it") }
  fun item(i: Int) = println("funitem $i")
  fun map(f: (Int) -> Unit) = f(5)
}
fun main() { Vm(Use(), "nm").go(); val v = Vm(Use(), "x"); str(v::name); v.map(v::item); val f: (Vm) -> String = Vm::name; println(f(v)); val g: (Vm) -> Int = Vm::name; println(g(v)) }
