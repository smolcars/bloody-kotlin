import kotlin.coroutines.*
import lib.*
fun <T> go(f: suspend () -> T): T { var r: Result<T>? = null; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }
fun main() {
    println(go { Sub().get().getOrThrow() })
    println(go { Sub2().get() })
    println(go { (Sub() as I).get() })
    println(go { Sub3().get().getOrThrow() })
    // Its other function of the name, without the context parameter, overrides nothing.
    println(go { with(5) { (InContext() as J).put() } })
    println(go { InContext().put() })
}
// FILE: lib/I.kt
package lib
interface I { suspend fun get(): Any? }
@JvmInline value class Id(val v: Int)
@JvmInline value class Name(val v: String)
interface J { context(n: Int) suspend fun put(): Any? }
class InContext : J {
    context(n: Int) override suspend fun put(): Any? = n
    suspend fun put(): Name = Name("nine")
}
// FILE: lib/JBase.java
package lib;
public abstract class JBase implements I {}
// FILE: lib/JMid.java
package lib;
public abstract class JMid extends JBase {}
// FILE: lib/Sub.kt
package lib
class Sub : JBase() { override suspend fun get(): Result<Int> = Result.success(42) }
class Sub2 : JBase() { override suspend fun get(): Id = Id(3) }
class Sub3 : JMid() { override suspend fun get(): Result<Int> = Result.success(43) }
