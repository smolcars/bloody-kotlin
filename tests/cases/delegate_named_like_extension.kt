import kotlin.reflect.KProperty
class D<T>(val v: T) { operator fun getValue(r: Any?, p: KProperty<*>): T = v }
open class Act { fun <T> T.own() = D(this) }
inline fun <reified T> Act.viewModel(noinline f: () -> T): Lazy<T> = lazy { f() }
fun Int.conv() = D(this + 1)
val conv by 3.conv()
val lazyTop by lazyTop { "x" }
fun lazyTop(f: () -> String) = lazy(f)
class VM(val n: Int)
class Screen : Act() {
  private val viewModel by viewModel { VM(4) }
  private val other: VM by viewModel { VM(5) }
  val own by 7.own()
  inner class In { val viewModel by viewModel { VM(6) }; fun go() = viewModel.n }
  val nested = object : Act() { val viewModel by viewModel { "obj" } }.viewModel
  fun go() = listOf(viewModel.n, other.n, own, In().go(), nested)
  fun Int.args(s: String) = D(s + this)
  val args by 1.args("a")
}
interface Fac { fun make(): D<String> = D("made") }
class F : Fac { val make by make(); val m2 by lazy { make() } }
enum class E { A; val desc by desc(); }
fun E.desc() = D(name)
fun main() { println(Screen().go()); println(conv); println(lazyTop); println(Screen().args); println(F().make); println(E.A.desc) }
