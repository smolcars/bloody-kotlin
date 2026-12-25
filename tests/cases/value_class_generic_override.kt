import kotlin.coroutines.*
@JvmInline value class Any1(val x: Any)
@JvmInline value class Int1(val x: Int)
@JvmInline value class Gen1<A>(val x: A)
interface Box<T> { val value: T; var item: T; fun get(): T; fun put(x: T): String; fun two(n: Int, x: T): T; fun T.ext(o: T): String; var T.prop: T; suspend fun wait(x: T): T; fun def(x: T): T = x }
class Impl<T>(override val value: T) : Box<T> { override var item = value; override fun get() = item; override fun put(x: T) = "put $x"; override fun two(n: Int, x: T) = x; override fun T.ext(o: T) = "$this/$o"; override var T.prop: T get() = this; set(v) { println("prop $this $v") }; override suspend fun wait(x: T) = x }
class DelegatedGeneric<T>(b: Box<T>) : Box<T> by b

class ResultDelegated(b: Box<Result<Int>>) : Box<Result<Int>> by b
open class ResultWritten(override val value: Result<Int>) : Box<Result<Int>> { override var item = value; override fun get() = item; override fun put(x: Result<Int>) = "w $x"; override fun two(n: Int, x: Result<Int>) = x; override fun Result<Int>.ext(o: Result<Int>) = "w $this/$o"; override var Result<Int>.prop: Result<Int> get() = this; set(v) { println("w $this $v") }; override suspend fun wait(x: Result<Int>) = x }
class ResultSub(v: Result<Int>) : ResultWritten(v) { override var item: Result<Int> get() = super.item; set(v) { println("sub $v"); super.item = v }; override fun put(x: Result<Int>) = "s " + super.put(x) }
@JvmInline value class ResultValue(val b: Box<Result<Int>>) : Box<Result<Int>> by b
interface ResultMid : Box<Result<Int>> { override fun put(x: Result<Int>): String; override var item: Result<Int> }
class ResultMidImpl(b: Box<Result<Int>>) : ResultMid, Box<Result<Int>> by b
class ResultMidDelegated(m: ResultMid) : ResultMid by m
class NullResultDelegated(b: Box<Result<Int>?>) : Box<Result<Int>?> by b

class AnyDelegated(b: Box<Any1>) : Box<Any1> by b
class AnyWritten(override val value: Any1) : Box<Any1> { override var item = value; override fun get() = item; override fun put(x: Any1) = "w $x"; override fun two(n: Int, x: Any1) = x; override fun Any1.ext(o: Any1) = "w $this/$o"; override var Any1.prop: Any1 get() = this; set(v) { println("w $this $v") }; override suspend fun wait(x: Any1) = x }
class NullAnyDelegated(b: Box<Any1?>) : Box<Any1?> by b
class IntDelegated(b: Box<Int1>) : Box<Int1> by b
class NullIntDelegated(b: Box<Int1?>) : Box<Int1?> by b
class GenDelegated(b: Box<Gen1<Int>>) : Box<Gen1<Int>> by b
class ResultLazy(l: Lazy<Result<Int>>) : Lazy<Result<Int>> by l
class ResultContinuation(c: Continuation<Result<Int>>) : Continuation<Result<Int>> by c
class ResultLazyWritten(override val value: Result<Int>) : Lazy<Result<Int>> { override fun isInitialized() = true }

fun co(f: suspend () -> Any?): Any? { var r: Any? = "none"; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); return r }
fun <T> generic(b: Box<T>, x: T) = with(b) { println("$value ${get()}"); item = x; println("$item ${put(x)} ${two(1, x)} ${x.ext(x)} ${def(x)}"); x.prop = x; println("${x.prop} ${co { wait(x) }}") }
fun results(b: Box<Result<Int>>, x: Result<Int>) = with(b) { println("$value ${get()}"); item = x; println("$item ${put(x)} ${two(1, x)} ${x.ext(x)}"); x.prop = x; println("${x.prop} ${co { wait(x) }}") }
fun main() {
  val r = Result.success(1); val s = Result.success(2); val a = Any1("a"); val b = Any1("b")
  with(ResultDelegated(Impl(r))) { println("$value ${get()}"); item = s; println("$item ${put(s)} ${two(1, s)} ${s.ext(r)}"); s.prop = r; println("${s.prop} ${co { wait(s) }}"); results(this, s); generic(this, s) }
  with(ResultWritten(r)) { println("$value ${get()}"); item = s; println("$item ${put(s)} ${two(1, s)} ${s.ext(r)}"); s.prop = r; println("${s.prop} ${co { wait(s) }}"); results(this, r); generic(this, s) }
  with(ResultSub(r)) { item = s; println("$item ${put(s)}"); (this as ResultWritten).item = r; println(item); generic(this, s) }
  with(ResultValue(Impl(r))) { item = s; println("$value $item ${put(s)} ${s.ext(r)}"); s.prop = r; println(co { wait(s) }); results(this, s); generic(this, s) }
  with(ResultMidDelegated(ResultMidImpl(Impl(r)))) { item = s; println("$item ${put(s)}"); val m: Box<Result<Int>> = this; m.item = r; println("$item ${m.put(s)}") }
  results(DelegatedGeneric(ResultWritten(r)), s); generic(NullResultDelegated(Impl(null)), s); generic(NullResultDelegated(Impl(r)), null)
  with(AnyDelegated(Impl(a))) { println("$value ${get()}"); item = b; println("$item ${put(b)} ${two(1, b)} ${b.ext(a)}"); b.prop = a; println("${b.prop} ${co { wait(b) }}"); generic(this, b) }
  with(AnyWritten(a)) { item = b; println("$value $item ${put(b)} ${two(1, b)} ${b.ext(a)}"); b.prop = a; println(co { wait(b) }); generic(this, b) }
  with(NullAnyDelegated(Impl(a))) { item = null; println("$value $item ${put(null)} ${two(1, b)} ${b.ext(null)}"); generic(this, null); generic(this, b) }
  generic(IntDelegated(Impl(Int1(1))), Int1(2)); generic(NullIntDelegated(Impl(null)), Int1(2)); generic(GenDelegated(Impl(Gen1(1))), Gen1(2))
  val l: Lazy<Result<Int>> = ResultLazy(lazy { r }); println("${ResultLazy(lazy { r }).value} ${l.value}")
  val w: Lazy<Result<Int>> = ResultLazyWritten(s); println("${ResultLazyWritten(s).value} ${w.value}")
  ResultContinuation(Continuation(EmptyCoroutineContext) { println(it) }).resume(r)
  val o = object : Box<Result<Int>> by Impl(r) {}; o.item = s; println("${o.item} ${o.put(s)}"); generic(o, r)
  val p = ResultWritten(r); val ref = p::item; ref.set(s); println("${ref.get()} ${listOf(r).map(p::put)}")
}
