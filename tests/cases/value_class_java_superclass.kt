import kotlin.coroutines.*
import lib.*
fun <T> go(f: suspend () -> T): T { var r: Result<T>? = null; f.startCoroutine(Continuation(EmptyCoroutineContext) { r = it }); return r!!.getOrThrow() }
fun main() {
    println(go { Sub().get().getOrThrow() })
    println(go { Sub2().get() })
    println(go { (Sub() as I).get() })
    println(go { Sub3().get().getOrThrow() })
    println(go { OfStrings().get(listOf("a")).getOrThrow() })
    println(go { (OfStrings() as Of<String>).get(listOf("a", "b")) })
    println(go { OfLists().get(listOf(listOf("a"))).getOrThrow() })
    println(go { OfLists().all(arrayOf(listOf("a"), listOf("b"))).getOrThrow() })
    println(go { (OfLists() as Of<List<String>>).all(arrayOf(listOf("a"))) })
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
interface Of<T> {
    suspend fun get(xs: List<T>): Any?
    suspend fun all(xs: Array<T>): Any? = null
}
// FILE: lib/JStrings.java
package lib;
public abstract class JStrings implements Of<String> {}
// FILE: lib/JLists.java
package lib;
import java.util.List;
public abstract class JLists implements Of<List<String>> {}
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
class OfStrings : JStrings() { override suspend fun get(xs: List<String>): Result<Int> = Result.success(xs.size) }
class OfLists : JLists() {
    override suspend fun get(xs: List<List<String>>): Result<Int> = Result.success(xs.size)
    override suspend fun all(xs: Array<List<String>>): Result<Int> = Result.success(xs.size)
}
