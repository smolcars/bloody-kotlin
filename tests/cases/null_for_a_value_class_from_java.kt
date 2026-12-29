import l.*

// A Java method that promises a value of a value class and returns null. That is refused where the expected type can't be null.
class OfSize<T : Size> { fun take(value: T): Any? = value }
class OfHolder<T : Holder> { fun take(value: T): Any? = value }
class Kept<T>(val value: T)
class Texts { operator fun plus(value: Any) = "$value" }
fun any(value: Any): Any? = value
fun step(name: String, f: () -> Any?) = println(name + " " + try { f() } catch (e: NullPointerException) { "refused" })
fun main() {
    val j = J()
    for (n in listOf(false, true)) {
        step("Any1 size") { Any1<Size>().take(j.size(n)) }
        step("Any1? size") { Any1<Size?>().take(j.size(n)) }
        step("OfSize size") { OfSize<Size>().take(j.size(n)) }
        step("OfNamedNull size") { OfNamedNull<Size>().take(j.size(n)) }
        step("Both size") { Both<Any, Size>().take(j.size(n)) }
        step("list size") { mutableListOf<Size>().also { it.add(j.size(n)) } }
        step("Any size") { val a: Any = j.size(n); a }
        step("Any? size") { val a: Any? = j.size(n); a }
        step("Named size") { val a: Named = j.size(n); a }
        step("argument size") { any(j.size(n)) }
        step("branch size") { val a: Any = if (n) j.size(n) else 1; a }
        step("operator size") { Texts() + j.size(n) }
        step("property size") { any(j.sure) }
        step("Kept size") { Kept(j.size(n)).value }
        step("Any1 holder") { Any1<Holder>().take(j.holder(n)) }
        step("Any1? holder") { Any1<Holder?>().take(j.holder(n)) }
        step("OfHolder holder") { OfHolder<Holder>().take(j.holder(n)) }
        step("list holder") { mutableListOf<Holder>().also { it.add(j.holder(n)) } }
        step("Any holder") { val a: Any = j.holder(n); a }
        step("Named holder") { val a: Named = j.holder(n); a }
        step("Any1 name") { Any1<Name>().take(j.name(n)) }
        step("Any name") { val a: Any = j.name(n); a }
        step("Named name") { val a: Named = j.name(n); a }
    }
}
// FILE: lib/l/Lib.kt
package l
interface Named { fun hi(): String }
@JvmInline value class Name(val value: String) : Named { override fun hi() = "hi $value" }
@JvmInline value class Size(val value: Float) : Named { override fun hi() = "size $value" }
@JvmInline value class Holder(val value: Any?) : Named { override fun hi() = "holder $value" }
class Values {
    fun name(n: Boolean): Any? = if (n) null else Name("n")
    fun size(n: Boolean): Any? = if (n) null else Size(1f)
    fun holder(n: Boolean): Any? = if (n) null else Holder(null)
}
class Any1<T> { fun take(value: T): Any? = value }
class OfNamedNull<T : Named?> { fun take(value: T): Any? = value?.hi() }
class Both<T, U : T> { fun take(value: U): Any? = value }
// FILE: lib/l/J.java
package l;
import org.jetbrains.annotations.NotNull;
public class J {
    public @NotNull Name name(boolean n) { return (Name) new Values().name(n); }
    public @NotNull Size size(boolean n) { return (Size) new Values().size(n); }
    public @NotNull Holder holder(boolean n) { return (Holder) new Values().holder(n); }
    public @NotNull Size getSure() { return size(true); }
}
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NotNull {}
