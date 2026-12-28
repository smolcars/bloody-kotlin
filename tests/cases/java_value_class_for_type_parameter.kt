import l.*

// A value of a value class from Java, for a type parameter with a bound or without: checked for null, and then the box or what it holds.
class Own<T : Int> { fun take(value: T): Any? = value }
fun step(name: String, f: () -> Any?) = println(name + " " + try { f() } catch (e: NullPointerException) { "refused" })
fun main() {
    val j = J()
    for (n in listOf(false, true)) {
        step("Any1 sureName") { Any1<Name>().take(j.sureName(n)) }
        step("Any2 sureName") { Any2<Name>().take(j.sureName(n)) }
        step("OfNamed sureName") { OfNamed<Name>().take(j.sureName(n)) }
        step("OfNamedNull sureName") { OfNamedNull<Name>().take(j.sureName(n)) }
        step("Both sureName") { Both<Any, Name>().take(j.sureName(n)) }
        step("Any1? sureName") { Any1<Name?>().take(j.sureName(n)) }
        step("list sureName") { mutableListOf<Name>().also { it.add(j.sureName(n)) } }
        step("run sureName") { Any1<Name>().take(run { j.sureName(n) }) }
        step("Any1 name") { Any1<Name>().take(j.name(n)) }
        step("Any2 name") { Any2<Name>().take(j.name(n)) }
        step("OfNamed name") { OfNamed<Name>().take(j.name(n)) }
        step("OfNamedNull name") { OfNamedNull<Name>().take(j.name(n)) }
        step("Both name") { Both<Any, Name>().take(j.name(n)) }
        step("Any1? name") { Any1<Name?>().take(j.name(n)) }
        step("list name") { mutableListOf<Name>().also { it.add(j.name(n)) } }
        step("run name") { Any1<Name>().take(run { j.name(n) }) }
        step("Any1 size") { Any1<Size>().take(j.size(n)) }
        step("Any2 size") { Any2<Size>().take(j.size(n)) }
        step("OfNamed size") { OfNamed<Size>().take(j.size(n)) }
        step("OfNamedNull size") { OfNamedNull<Size>().take(j.size(n)) }
        step("Both size") { Both<Any, Size>().take(j.size(n)) }
        step("Any1? size") { Any1<Size?>().take(j.size(n)) }
        step("list size") { mutableListOf<Size>().also { it.add(j.size(n)) } }
        step("run size") { Any1<Size>().take(run { j.size(n) }) }
        step("Any1 holder") { Any1<Holder>().take(j.holder(n)) }
        step("Any2 holder") { Any2<Holder>().take(j.holder(n)) }
        step("OfNamed holder") { OfNamed<Holder>().take(j.holder(n)) }
        step("OfNamedNull holder") { OfNamedNull<Holder>().take(j.holder(n)) }
        step("Both holder") { Both<Any, Holder>().take(j.holder(n)) }
        step("Any1? holder") { Any1<Holder?>().take(j.holder(n)) }
        step("list holder") { mutableListOf<Holder>().also { it.add(j.holder(n)) } }
        step("run holder") { Any1<Holder>().take(run { j.holder(n) }) }
        step("OfName<Name> sureName") { OfName<Name>().take(j.sureName(n)) }
        step("OfNull<Name> sureName") { OfNull<Name>().take(j.sureName(n)) }
        step("OfNull<Name?> sureName") { OfNull<Name?>().take(j.sureName(n)) }
        step("OfName<Name> name") { OfName<Name>().take(j.name(n)) }
        step("OfNull<Name> name") { OfNull<Name>().take(j.name(n)) }
        step("OfNull<Name?> name") { OfNull<Name?>().take(j.name(n)) }
    }
    for (n in listOf(false)) {
        step("Any1 sureSize") { Any1<Size>().take(j.sureSize(n)) }
        step("Any2 sureSize") { Any2<Size>().take(j.sureSize(n)) }
        step("OfNamed sureSize") { OfNamed<Size>().take(j.sureSize(n)) }
        step("OfNamedNull sureSize") { OfNamedNull<Size>().take(j.sureSize(n)) }
        step("Both sureSize") { Both<Any, Size>().take(j.sureSize(n)) }
        step("Any1? sureSize") { Any1<Size?>().take(j.sureSize(n)) }
        step("list sureSize") { mutableListOf<Size>().also { it.add(j.sureSize(n)) } }
        step("run sureSize") { Any1<Size>().take(run { j.sureSize(n) }) }
        step("Any1 sureHolder") { Any1<Holder>().take(j.sureHolder(n)) }
        step("Any2 sureHolder") { Any2<Holder>().take(j.sureHolder(n)) }
        step("OfNamed sureHolder") { OfNamed<Holder>().take(j.sureHolder(n)) }
        step("OfNamedNull sureHolder") { OfNamedNull<Holder>().take(j.sureHolder(n)) }
        step("Both sureHolder") { Both<Any, Holder>().take(j.sureHolder(n)) }
        step("Any1? sureHolder") { Any1<Holder?>().take(j.sureHolder(n)) }
        step("list sureHolder") { mutableListOf<Holder>().also { it.add(j.sureHolder(n)) } }
        step("run sureHolder") { Any1<Holder>().take(run { j.sureHolder(n) }) }
    }
    step("getter") { Any1<Name>().take(j.sure) }
    step("same") { OfNamedNull<Name>().take(J.same(Name("a"))) }
    for (n in listOf(false, true)) {
        step("OfInt sureInt") { OfInt<Int>().take(j.sureInt(n)) }
        step("Any1 sureInt") { Any1<Int>().take(j.sureInt(n)) }
        step("OfInt own") { Own<Int>().take(j.sureInt(n)) }
    }
}
// FILE: lib/l/Lib.kt
package l
interface Named { fun hi(): String }
@JvmInline value class Name(val value: String) : Named { override fun hi() = "hi $value" }
@JvmInline value class Size(val value: Float) : Named { override fun hi() = "size $value" }
@JvmInline value class Holder(val value: Any?) : Named { override fun hi() = "holder $value" }
class Values { fun name(n: Boolean): Any? = if (n) null else Name("n"); fun size(n: Boolean): Any? = if (n) null else Size(1f); fun holder(n: Boolean): Any? = if (n) null else Holder(null) }
class Any1<T> { fun take(value: T): Any? = value }
class Any2<T : Any> { fun take(value: T): Any? = value }
class OfName<T : Name> { fun take(value: T): Any? = value }
class OfNull<T : Name?> { fun take(value: T): Any? = value }
class OfInt<T : Int> { fun take(value: T): Any? = value }
class OfNamed<T : Named> { fun take(value: T): Any? = value.hi() }
class OfNamedNull<T : Named?> { fun take(value: T): Any? = value?.hi() }
class Both<T, U : T> { fun take(value: U): Any? = value }
// FILE: lib/l/J.java
package l;
import org.jetbrains.annotations.NotNull;
public class J {
    public @NotNull Name sureName(boolean n) { return (Name) new Values().name(n); }
    public Name name(boolean n) { return (Name) new Values().name(n); }
    public @NotNull Size sureSize(boolean n) { return (Size) new Values().size(n); }
    public Size size(boolean n) { return (Size) new Values().size(n); }
    public @NotNull Holder sureHolder(boolean n) { return (Holder) new Values().holder(n); }
    public Holder holder(boolean n) { return (Holder) new Values().holder(n); }
    public @NotNull Integer sureInt(boolean n) { return n ? null : 1; }
    public static <T> T same(T t) { return t; }
    public @NotNull Name getSure() { return sureName(true); }
}
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NotNull {}
