import kotlin.coroutines.*
// No declaration may name Result: the delegated resumeWith has to load it.
interface Active<in T> : Continuation<T> { val isActive: Boolean }
class Plain<T>(c: Continuation<T>) : Continuation<T> by c
class Both<T>(c: Continuation<T>) : Active<T>, Continuation<T> by c { override val isActive = true }
class Ints(c: Continuation<Int>) : Continuation<Int> by c
fun <T> anonymous(c: Continuation<T>): Continuation<T> = object : Active<T>, Continuation<T> by c { override val isActive = false }
fun <T> local(c: Continuation<T>): Continuation<T> { class X : Continuation<T> by c; return X() }
fun <T> show(name: String) = Continuation<T>(EmptyCoroutineContext) { println("$name $it") }
fun main() {
  Plain(show<Int>("plain")).resume(1)
  val both = Both(show<String>("both")); both.resume("b"); both.resumeWith(Result.success("c")); println(both.isActive)
  anonymous(show<Int>("anonymous")).resume(2)
  local(show<Int?>("local")).resume(null)
  Ints(show("ints")).resumeWithException(IllegalStateException("x"))
  suspend { suspendCoroutine<Int> { Plain(it).resume(4) } }.startCoroutine(Both(show("started")))
}
