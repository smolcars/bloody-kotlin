// A reference to a property that only its class can set is no KMutableProperty elsewhere. One to an `is` method of Java is a function.
import java.io.File
import kotlin.reflect.*
class Acc(o: Int) { var bal = o; private set; var q = 1; var r = 2; protected set; fun own() = listOf("b" to Acc::bal, "q" to Acc::q)[0].second.set(this, 5)
  fun own2() { id(::bal).set(7); id(this::r).set(8) } }
fun <T> id(x: T): T = x
fun <T> two(x: T, y: T): T = x
fun z0() = 0
fun z1(x: Int) = x
fun main() {
  val a = Acc(3); val l = listOf("b" to Acc::bal, "q" to Acc::q); println(l.map { it.second.get(a) })
  println(id(Acc::bal).get(a)); println(id(a::bal).name); println(listOf(Acc::bal, Acc::q).size); println(("b" to Acc::bal).second.name); println(id(a::r).get())
  a.own(); println(a.bal); a.own2(); println(a.bal); println(a.r); println(id(Acc::bal) is KMutableProperty1<*, *>)
  for ((n, c) in listOf("dir" to File::isDirectory, "file" to File::isFile)) println("$n ${c(File("/"))}")
  println(mapOf("d" to File::isDirectory, "n" to File::getName).size); println(listOf(listOf(Thread::isDaemon), listOf(Thread::isAlive)).size)
  println(listOf(File::isDirectory, File::isFile).map { it(File("/")) }); println(id(Thread::isDaemon)(Thread.currentThread())); println(id(arrayListOf(1)::isEmpty)())
  val p = "d" to File::isDirectory; println(p.second(File("/"))); println(listOf("a" to ::z0, "b" to ::z1).map { it.second.name }); println(two(two(::z0, ::z1), ::z0).name)
  println(listOf(1 to id(::z0), 2 to id(::z1)).size); println(id(if (a.q == 1) ::z0 else ::z0)()); val t = if (a.q == 1) File::isDirectory else File::isFile; println(t(File("/")))
  println((if (a.q == 1) id(::z0) else two(::z0, ::z0)).name); println(listOf(::z0 to Acc::bal, ::z0 to Acc::q).map { it.second.name })
}
