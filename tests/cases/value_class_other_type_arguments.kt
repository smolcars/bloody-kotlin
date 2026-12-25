// A function whose parameter has other type arguments than an inherited one's overrides nothing and returns its value class unboxed.
import kotlin.coroutines.*
import lib.*
fun co(n: String, f: suspend () -> Any?) { f.startCoroutine(Continuation(EmptyCoroutineContext) { println(n + " " + it.getOrThrow()) }) }
fun main() {
    co("mutOut") { MutOut().get(mutableListOf(1) as MutableList<out Int>).text }
    co("mutNull") { MutNull().get(mutableListOf<Int?>(1)).text }
    co("arrIn") { ArrIn().get(arrayOf("x") as Array<in String>).text }
    co("extMut") { ExtMut().get(mutableListOf<Number>(1)).text }
    co("supMut") { SupMut().get(mutableListOf<Number>(1)).text }
    co("superStar") { SuperStar().get(listOf(1)).text }
    co("rawStr") { RawStr().get(listOf("a")).text }
    co("rawMutStr") { RawMutStr().get(mutableListOf("a")).text }
    co("rawBoxStr") { RawBoxStr().get(Box("a")).text }
    co("rawBoxOut") { RawBoxOut().get(Box("a")).text }
    co("nestExt") { NestExt().get(listOf(mutableListOf(1))).text }
    co("cmpAny") { CmpAny().get(1 as Comparable<Any?>).text }
}
// FILE: lib/I.kt
package lib
@JvmInline value class Name(val text: String)
class Box<T>(val v: T)
interface I<T> { suspend fun get(x: T): Any? = "base" }
// FILE: lib/JExt.java
package lib;
public abstract class JExt implements I<java.util.List<? extends Number>> {}
// FILE: lib/JSup.java
package lib;
public abstract class JSup implements I<java.util.List<? super Number>> {}
// FILE: lib/JRaw.java
package lib;
public abstract class JRaw implements I<java.util.List> {}
// FILE: lib/JRawBox.java
package lib;
public abstract class JRawBox implements I<Box> {}
// FILE: lib/JArr.java
package lib;
public abstract class JArr implements I<String[]> {}
// FILE: lib/JNest.java
package lib;
public abstract class JNest implements I<java.util.List<java.util.List<? extends Number>>> {}
// FILE: lib/K.kt
package lib
class MutOut : I<MutableList<Int>> { suspend fun get(x: MutableList<out Int>): Name = Name("ok") }
class MutNull : I<MutableList<Int>> { suspend fun get(x: MutableList<Int?>): Name = Name("ok") }
class ArrIn : JArr() { suspend fun get(x: Array<in String>): Name = Name("ok") }
class ExtMut : JExt() { suspend fun get(x: MutableList<Number>): Name = Name("ok") }
class SupMut : JSup() { suspend fun get(x: MutableList<Number>): Name = Name("ok") }
class SuperStar : JSup() { suspend fun get(x: List<*>): Name = Name("ok") }
class RawStr : JRaw() { suspend fun get(x: List<String>): Name = Name("ok") }
class RawMutStr : JRaw() { suspend fun get(x: MutableList<String>): Name = Name("ok") }
class RawBoxStr : JRawBox() { suspend fun get(x: Box<String>): Name = Name("ok") }
class RawBoxOut : JRawBox() { suspend fun get(x: Box<out Any>): Name = Name("ok") }
class NestExt : JNest() { suspend fun get(x: List<MutableList<Number>>): Name = Name("ok") }
class CmpAny : I<Comparable<*>> { suspend fun get(x: Comparable<Any?>): Name = Name("ok") }
