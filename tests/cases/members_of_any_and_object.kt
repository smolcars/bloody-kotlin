// `Any` has three functions. `java.lang.Object`, which is another type to Kotlin, also has those for threads.
// FILE: Main.kt
// CASE: members that Any doesn't have
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
class C<T>(val v: T)

fun f(a: Any, n: Any?, s: String, c: C<Any>, l: List<Any>, j: java.util.ArrayList<Any>) {
    a.wait()
    a.notify()
    a.getClass()
    a.clone()
    a.finalize()
    n?.notify()
    n!!.notifyAll()
    s.notify()
    c.v.notify()
    l[0].notify()
    j.get(0).notify()
    a.apply { wait(1L) }
    a::notify
    Any::notify
    Any().notify()
}
fun <T : Any> g(x: T) { x.notify(); x.hashCode() }
fun Any.lock() { notify() }
fun Any.unlock() { this.notify() }
class S : Runnable {
    override fun run() { super.wait(); super.getClass(); super.clone(); super.finalize(); println(super.toString()) }
    fun ofInterface() { super<Runnable>.notify(); super<Runnable>.clone() }
}

fun main() {}
// CASE: extensions with their names
fun Any.notify() = "notified"
fun Any.wait(time: String) = "waited $time"
fun <T> T.getClass() = "class"

fun main() {
    val a: Any = "a"
    println(a.notify() + a.wait("long") + a.getClass())
    println(with(a) { notify() + wait("") + getClass() })
    println((a::notify)() + (Any::notify)(a))
}
// CASE: members of Object
import java.lang.Object as O

class K : java.lang.Object() {
    var done = false
    fun f() { synchronized(this) { notify() } }
    fun g() = clone()
    fun h() { synchronized(this) { super.notify() } }
    inner class In { fun h() { synchronized(this@K) { super@K.notifyAll() } } }
    override fun toString() = "K"
}
class Copied(val x: Int) : Cloneable { fun copy() = super.clone() as Copied }
fun <T : java.lang.Object> t(x: T) = synchronized(x) { x.notify() }
fun Any.lock() = synchronized(this) { (this as O).notify() }

fun main() {
    val a: Any = K()
    K().f()
    K().h()
    K().In().h()
    println(Copied(3).copy().x)
    t(K())
    a.lock()
    synchronized(a) { (a as java.lang.Object).wait(1L) }
    synchronized(a) { if (a is java.lang.Object) a.notifyAll() }
    synchronized(a) { a.apply { this as java.lang.Object; notify() } }
    synchronized(a) { with(a as java.lang.Object) { notify() } }
    val o = O()
    synchronized(o) { o.notify() }
    println(runCatching { K().g() }.exceptionOrNull())
    println(listOf(a, a.toString(), a == a))
}
// CASE: super in a class inside one that extends Object
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY JETBRAINS: Main.kt:14:54: warning: PLATFORM_CLASS_MAPPED_TO_KOTLIN
// FILE: Main.kt
@Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
open class Out : java.lang.Object() {
    fun f() { super.notify() }
    inner class In {
        fun f() { super.notify() }
        fun g() { super@Out.notify() }
        fun h() { super.toString() }
    }
    val o = object { fun f() { super.wait() } }
    fun later() = { super.notifyAll() }
}
class Plain {
    inner class Sub : java.lang.Object() { fun f() { super.notify(); super@Plain.notify() } }
}
class Copied : Cloneable { inner class In { fun f() = super.clone(); fun g() = super@Copied.clone() } }
