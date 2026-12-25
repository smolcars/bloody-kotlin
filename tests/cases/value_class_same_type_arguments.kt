// A type argument can be written in several ways. An override that writes it differently returns its Result boxed too.
import kotlin.coroutines.*
import kotlin.reflect.KClass
import lib.*
fun co(f: suspend () -> Any?) { f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) }) }
fun main() {
    co { A().get(listOf(1)).getOrThrow() }
    co { B().get(listOf(1)).getOrThrow() }
    co { C().get(listOf(1)).getOrThrow() }
    co { D().get(Int::class).getOrThrow() }
    co { E().get(Box(1)).getOrThrow() }
    co { F().get(1).getOrThrow() }
    co { G().get(mapOf("x" to listOf(1))).getOrThrow() }
    co { H().get(listOf(1)).getOrThrow() }
    co { J().get(mutableListOf(1)).getOrThrow() }
    co { K().get(listOf(1)).getOrThrow() }
    co { L().get(Cell(1)).getOrThrow() }
    co { M().get(Cell(1)).getOrThrow() }
}
// FILE: lib/I.kt
package lib
interface I<T> { suspend fun get(x: T): Any? }
class Box<T : Number>(val value: T)
class Cell<T>(val value: T)
// FILE: lib/JB.java
package lib;
public abstract class JB implements I<Cell> {}
// FILE: lib/JH.java
package lib;
public abstract class JH implements I<java.util.List> {}
// FILE: lib/JK.java
package lib;
public abstract class JK implements I<java.util.List<?>> {}
// FILE: lib/K.kt
package lib
import kotlin.reflect.KClass
class A : I<List<*>> { override suspend fun get(x: List<Any?>): Result<Int> = Result.success(1) }
class B : I<List<Any?>> { override suspend fun get(x: List<*>): Result<Int> = Result.success(2) }
class C : I<List<Number>> { override suspend fun get(x: List<out Number>): Result<Int> = Result.success(3) }
class D : I<KClass<*>> { override suspend fun get(x: KClass<out Any>): Result<Int> = Result.success(4) }
class E : I<Box<*>> { override suspend fun get(x: Box<out Number>): Result<Int> = Result.success(5) }
class F : I<Comparable<*>> { override suspend fun get(x: Comparable<Nothing>): Result<Int> = Result.success(6) }
class G : I<Map<String, List<*>>> { override suspend fun get(x: Map<String, List<Any?>>): Result<Int> = Result.success(7) }
class H : JH() { override suspend fun get(x: List<*>): Result<Int> = Result.success(8) }
class J : JH() { override suspend fun get(x: MutableList<Any?>): Result<Int> = Result.success(9) }
class K : JK() { override suspend fun get(x: List<Any?>): Result<Int> = Result.success(10) }
class L : JB() { override suspend fun get(x: Cell<Any?>): Result<Int> = Result.success(11) }
class M : JB() { override suspend fun get(x: Cell<*>): Result<Int> = Result.success(12) }
