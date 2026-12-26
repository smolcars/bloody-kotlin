// @Suppress turns off the error of an override whose type doesn't fit, as
// long as the JVM sees the overridden type: the null comes through.
// FILE: J.java
public abstract class J {
  public abstract Object bind(Object o);
  public String call() { return "call " + bind("x") + " " + bind(null); }
}
// FILE: Main.kt
abstract class Base : J() {
  abstract override fun bind(o: Any?): Any
  open suspend fun later(): String = "later"
  open fun list(): List<String> = listOf("a")
  open val p: String get() = "p"
  open var v: String = "v"
}

class D : Base() {
  @Suppress("RETURN_TYPE_MISMATCH_ON_OVERRIDE")
  override fun bind(o: Any?): Any? = o
  @Suppress("return_type_mismatch_on_override")
  override suspend fun later(): String? = null
  @Suppress("RETURN_TYPE_MISMATCH_ON_OVERRIDE")
  override fun list(): List<Int>? = listOf(1)
  @Suppress("PROPERTY_TYPE_MISMATCH_ON_OVERRIDE")
  override val p: String? get() = null
  @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
  override var v: String? = null
}

open class S { open val x: String = "x" }
class VarOverVal(@Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE") override var x: String?) : S()

@Suppress("RETURN_TYPE_MISMATCH_ON_OVERRIDE")
class OnClass<T : Any> : I<T> {
  override fun get(): T? = null
}
interface I<T> { fun get(): T }

fun main() {
  val b: Base = D()
  println("${b.bind(null)} ${b.bind(1)} ${b.call()}")
  println("${b.list()} ${b.p} ${b.v}")
  b.v = "set"
  println("${b.v} ${D().v?.length}")
  println("${VarOverVal(null).x} ${(VarOverVal(null) as S).x}")
  println("${OnClass<String>().get()} ${(OnClass<Int>() as I<Int>).get()}")
  try { println(b.p.length) } catch (e: NullPointerException) { println("null") }
}
