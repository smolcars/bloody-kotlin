// Kotlin classes that override through a Java class with these type arguments return their Result boxed.
import kotlin.coroutines.*
import lib.*
fun co(f: suspend () -> Any?) { f.startCoroutine(Continuation(EmptyCoroutineContext) { println(it.getOrThrow()) }) }
fun main() {
    co { A().get(listOf(1)).getOrThrow() }
    co { B().get(listOf(1)).getOrThrow() }
    co { C().get(arrayOf("x")).getOrThrow() }
    co { D().get(mutableMapOf("x" to listOf(1))).getOrThrow() }
    co { E().get { 1 }.getOrThrow() }
    co { (A() as I<List<Number>>).get(listOf(1)) }
}
// FILE: lib/I.kt
package lib
interface I<T> { suspend fun get(x: T): Any? }
// FILE: lib/JA.java
package lib;
import java.util.*;
public abstract class JA implements I<List<? extends Number>> {}
// FILE: lib/JB.java
package lib;
import java.util.*;
public abstract class JB implements I<List<?>> {}
// FILE: lib/JC.java
package lib;
public abstract class JC implements I<String[]> {}
// FILE: lib/JD.java
package lib;
import java.util.*;
public abstract class JD implements I<Map<String, List<Integer>>> {}
// FILE: lib/JE.java
package lib;
public abstract class JE implements I<kotlin.jvm.functions.Function0<Integer>> {}
// FILE: lib/K.kt
package lib
class A : JA() { override suspend fun get(x: List<Number>): Result<Int> = Result.success(x.size) }
class B : JB() { override suspend fun get(x: List<*>): Result<Int> = Result.success(x.size) }
class C : JC() { override suspend fun get(x: Array<String>): Result<Int> = Result.success(x.size) }
class D : JD() { override suspend fun get(x: MutableMap<String, List<Int>>): Result<Int> = Result.success(x.size) }
class E : JE() { override suspend fun get(x: () -> Int): Result<Int> = Result.success(x()) }
