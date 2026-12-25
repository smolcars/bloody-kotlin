// FILE: lib/Lib.kt
package lib
@JvmInline value class Id(val x: Any)
interface Box<T> { var item: T; fun get(): T; fun put(x: T): String; fun T.ext(o: T): String; var T.prop: T; suspend fun wait(x: T): T; suspend fun name(x: T): String }
open class Results : Box<Result<Int>> { override var item = Result.success(0); override fun get() = item; override fun put(x: Result<Int>) = "put $x"; override fun Result<Int>.ext(o: Result<Int>) = "$this/$o"; override var Result<Int>.prop: Result<Int> get() = this; set(v) { println("prop $this $v") }; override suspend fun wait(x: Result<Int>) = x; override suspend fun name(x: Result<Int>) = "name $x" }
open class Ids : Box<Id> { override var item = Id(0); override fun get() = item; override fun put(x: Id) = "put $x"; override fun Id.ext(o: Id) = "$this/$o"; override var Id.prop: Id get() = this; set(v) { println("prop $this $v") }; override suspend fun wait(x: Id) = x; override suspend fun name(x: Id) = "name $x" }
class DelegatedResults(b: Box<Result<Int>>) : Box<Result<Int>> by b
class DelegatedIds(b: Box<Id>) : Box<Id> by b
interface Mid : Box<Result<Int>> { override fun put(x: Result<Int>): String; override var item: Result<Int> }
class MidImpl : Results(), Mid
@JvmInline value class Value(val z: String) : Box<Result<Int>> { override var item: Result<Int> get() = Result.success(z.length); set(v) { println("$z $v") }; override fun get() = item; override fun put(x: Result<Int>) = "$z $x"; override fun Result<Int>.ext(o: Result<Int>) = "$z $this/$o"; override var Result<Int>.prop: Result<Int> get() = this; set(v) { println("$z $this $v") }; override suspend fun wait(x: Result<Int>) = x; override suspend fun name(x: Result<Int>) = "$z $x" }
// FILE: Main.kt
import kotlin.coroutines.*
import lib.*
class SubResults : Results() { override var item: Result<Int> get() = super.item; set(v) { super.item = v }; override fun put(x: Result<Int>) = "sub " + super.put(x) }
class SubIds : Ids() { override var item: Id get() = super.item; set(v) { super.item = v }; override fun put(x: Id) = "sub " + super.put(x) }
class MyResults(b: Results) : Box<Result<Int>> by b
class MyIds(b: Ids) : Box<Id> by b
class MyMid(b: Mid) : Mid by b
class Mine<T>(b: Box<T>) : Box<T> by b
fun co(f: suspend () -> Any?): Any? { var r: Any? = "none"; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); return r }
fun <T> generic(b: Box<T>, x: T) = with(b) { item = x; println("$item ${get()} ${put(x)} ${x.ext(x)}"); x.prop = x; println("${x.prop} ${co { wait(x) }} ${co { name(x) }}") }
fun main() {
  val r = Result.success(1); val i = Id("i")
  with(Results()) { item = r; println("$item ${get()} ${put(r)} ${r.ext(r)}"); r.prop = r; println("${r.prop} ${co { wait(r) }} ${co { name(r) }}") }
  with(Ids()) { item = i; println("$item ${get()} ${put(i)} ${i.ext(i)}"); i.prop = i; println("${i.prop} ${co { wait(i) }} ${co { name(i) }}") }
  with(DelegatedResults(Results())) { item = r; println("$item ${get()} ${put(r)} ${r.ext(r)}"); r.prop = r; println("${r.prop} ${co { wait(r) }} ${co { name(r) }}") }
  with(DelegatedIds(Ids())) { item = i; println("$item ${get()} ${put(i)} ${i.ext(i)}"); i.prop = i; println("${i.prop} ${co { wait(i) }} ${co { name(i) }}") }
  with(Value("v")) { item = r; println("$item ${get()} ${put(r)} ${r.ext(r)}"); r.prop = r; println("${r.prop} ${co { wait(r) }} ${co { name(r) }}") }
  with(MyResults(Results())) { item = r; println("$item ${put(r)} ${r.ext(r)} ${co { wait(r) }}") }
  with(MyIds(Ids())) { item = i; println("$item ${put(i)} ${i.ext(i)} ${co { wait(i) }}") }
  with(MyMid(MidImpl())) { item = r; println("$item ${put(r)} ${r.ext(r)}") }
  val m: Mid = MidImpl(); m.item = r; println("${m.item} ${m.put(r)}")
  val n: Results? = Results(); n?.item = r; println("${n?.item} ${n?.put(r)} ${co { n?.wait(r) }}")
  val f = Results(); val p = f::item; p.set(r); println("${p.get()} ${(f::put)(r)} ${co { (f::wait)(r) }}")
  generic(Results(), r); generic(Ids(), i); generic(DelegatedResults(Results()), r); generic(DelegatedIds(Ids()), i); generic(Value("w"), r)
  generic(SubResults(), r); generic(SubIds(), i); generic(MyResults(Results()), r); generic(MyIds(Ids()), i); generic(Mine(Results()), r); generic(Mine(Ids()), i)
}
