@JvmInline value class Any1(val x: Any)
@JvmInline value class Int1(val x: Int)
interface Box<T> { fun def(x: T): T = x; val none: T? get() = null; fun put(x: T): String }
class Impl<T> : Box<T> { override fun put(x: T) = "put $x" }
interface Mid : Box<String> { override fun def(x: String) = "mid $x" }
@JvmInline value class Results(val b: Box<Result<Int>>) : Box<Result<Int>> by b
@JvmInline value class Anys(val b: Box<Any1>) : Box<Any1> by b
@JvmInline value class Ints(val b: Box<Int1>) : Box<Int1> by b
@JvmInline value class Strings(val b: Box<String>) : Box<String> by b
@JvmInline value class Mids(val b: Mid) : Mid by b
@JvmInline value class OwnString(val b: String) : Box<String> { override fun def(x: String) = "own $x"; override fun put(x: String) = b + x }
@JvmInline value class OwnAny(val b: String) : Box<Any1> { override fun def(x: Any1) = Any1("own $x"); override fun put(x: Any1) = b + x }
@JvmInline value class OwnMid(val b: String) : Mid { override fun put(x: String) = b + x }
fun <T> generic(b: Box<T>, x: T) = println("${b.def(x)} ${b.none} ${b.put(x)}")
fun main() {
  val r = Result.success(1)
  with(Results(Impl())) { println("${def(r)} $none ${put(r)}"); generic(this, r) }
  with(Anys(Impl())) { println("${def(Any1(1))} $none ${put(Any1(1))}"); generic(this, Any1(2)) }
  with(Ints(Impl())) { println("${def(Int1(1))} $none ${put(Int1(1))}"); generic(this, Int1(2)) }
  with(Strings(Impl())) { println("${def("s")} $none ${put("s")}"); generic(this, "t") }
  with(OwnString("b")) { println("${def("s")} $none ${put("s")}"); generic(this, "t") }
  with(OwnAny("b")) { println("${def(Any1("s"))} $none ${put(Any1("s"))}"); generic(this, Any1("t")) }
  with(OwnMid("b")) { println("${def("s")} $none ${put("s")}"); generic(this, "t"); val m: Mid = this; println(m.def("u")) }
  with(Mids(OwnMid("b"))) { println("${def("s")} $none ${put("s")}"); generic(this, "t") }
}
