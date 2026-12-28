import kotlin.coroutines.*
import l.*

// A value of a Java type for a parameter of type T : Size is checked for null, and passed as the float that it holds.
class Own<T : Size> { fun take(value: T): Any? = value }
class OwnInt<T : Int> { fun take(value: T): Any? = value }
class OwnAny<T : Holder> { fun take(value: T): Any? = value }
class OwnNullable<T : Size?> { fun take(value: T): Any? = value }
fun step(name: String, f: () -> Any?) = println(name + " " + try { f() } catch (e: NullPointerException) { "refused" })
fun main() {
    val j = J()
    for (n in listOf(false, true)) {
        step("float") { Box<Size>().take(j.size(n)) }
        step("float from a property") { Box<Size>().take(j.held) }
        step("float from a val") { val s = j.size(n); Box<Size>().take(s) }
        step("float from an if") { Box<Size>().take(if (n) j.size(true) else j.size(false)) }
        step("long") { IdBox<Id>().take(1, j.id(n), 2) }
        step("string") { NameBox<Name>().take(j.name(n)) }
        step("nullable") { NullableBox<Size?>().take(j.size(n)) }
        step("nullable bound") { NullableBox<Size>().take(j.size(n)) }
        step("own") { Own<Size>().take(j.size(n)) }
        step("own nullable") { OwnNullable<Size?>().take(j.size(n)) }
        step("suspend") { var r: Any? = null; suspend { Box<Size>().later(j.size(n), 1) }.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); r }
    }
    for (n in 0..2) {
        step("anything") { AnyBox<Holder>().take(j.holder(n)) }
        step("own anything") { OwnAny<Holder>().take(j.holder(n)) }
    }
    step("generic anything") { AnyBox<Holder>().take(J.same(Holder(null))) }
    step("own generic anything") { OwnAny<Holder>().take(J.same(Holder(null))) }
    step("generic") { Box<Size>().take(J.same(Size(1f))) }
    step("generic null") { Box<Size>().take(J.nil(Size(1f))) }
    step("int") { OwnInt<Int>().take(J.same(1)) }
    step("int null") { OwnInt<Int>().take(J.nil(1)) }
}
// FILE: lib/Lib.kt
package l
@JvmInline value class Size(val value: Float)
@JvmInline value class Id(val value: Long)
@JvmInline value class Name(val value: String)
@JvmInline value class Holder(val value: Any?)
class Box<T : Size> {
    fun take(value: T): Any? = value
    suspend fun later(value: T, n: Int): Any? = listOf(value, n)
}
class IdBox<T : Id> { fun take(a: Int, value: T, b: Int): Any? = listOf(a, value, b) }
class NameBox<T : Name> { fun take(value: T): Any? = value }
class NullableBox<T : Size?> { fun take(value: T): Any? = value }
class AnyBox<T : Holder> { fun take(value: T): Any? = value }
class Values {
    fun holder(n: Int): Any? = if (n == 0) null else Holder(if (n == 1) null else "h")
    fun size(n: Boolean): Any? = if (n) null else Size(2f)
    fun id(n: Boolean): Any? = if (n) null else Id(3)
    fun name(n: Boolean): Any? = if (n) null else Name("n")
}
// FILE: lib/l/J.java
package l;
public class J {
    public Size size(boolean n) { return (Size) new Values().size(n); }
    public Size getHeld() { return size(false); }
    public Holder holder(int n) { return (Holder) new Values().holder(n); }
    public Id id(boolean n) { return (Id) new Values().id(n); }
    public Name name(boolean n) { return (Name) new Values().name(n); }
    public static <T> T same(T t) { return t; }
    public static <T> T nil(T t) { return null; }
}
