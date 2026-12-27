// FILE: J.java
public class J {
 public static <T> T nil() {return null;}
 public static <T> T other() {return (T) new Object();}
 public static <T> T take(T a) {return null;}
 public static String str() {return null;}
 public static <T> T num() {return (T) Integer.valueOf(1);}
 public static <T extends Number> T number() {return null;}
 public static <T extends Long> T lng() {return (T) Long.valueOf(1L);}
 public static <T extends CharSequence> T chars() {return null;}
 public static <T extends Runnable> T run() {return null;}
}
// FILE: Main.kt
// A branch's unused value is checked for null and cast to the branches' type.
fun t(n: String, f: () -> Unit) { try { f(); println("$n ok") } catch (e: Throwable) { println("$n ${e.javaClass.name} ${if (e is NullPointerException) e.message else ""}") } }
class Bad : RuntimeException()
@JvmInline value class V(val s: String)
@JvmInline value class VI(val i: Int)
@JvmInline value class VN(val s: String?)
open class Open
class Final
fun one(c: Boolean, n: Int) {
    try { J.nil() } catch (e: Bad) { "s" }
}
fun two() { try { J.nil() } catch (e: Bad) { 1 } }
fun three() { try { J.other() } catch (e: Bad) { "s" } }
fun four() { try { J.other() } catch (e: Bad) { 1L } }
fun five() { try { J.other() } catch (e: Bad) { 'c' } }
fun six() { try { J.other() } catch (e: Bad) { V("a") } }
fun seven() { try { J.nil() } catch (e: Bad) { V("a") } }
fun eight(c: Boolean) { if (c) J.other() else "s" }
fun nine(c: Boolean) { if (c) J.nil() else 1 }
fun ten(n: Int) { when (n) { 1 -> J.other(); 2 -> "x"; else -> "y" } }
fun eleven(n: Int) { when (n) { 1 -> J.nil(); 2 -> 1; else -> 2 } }
fun twelve() { try { J.str() } catch (e: Bad) { "s" } }
fun thirteen() { try { J.other() } catch (e: Bad) { throw e } }
fun fourteen() { try { J.other() } catch (e: Bad) { listOf(1) } }
fun fifteen() { try { "s" } catch (e: Bad) { J.other() } finally { print("") } }
fun sixteen() { try { J.other() } catch (e: Bad) { true } }
fun seventeen(): Any { val x: String = try { J.nil() } catch (e: Bad) { "s" }; return x }
fun eighteen(): Any { val x: String = J.nil(); return x }
fun nineteen() { try { J.other() } catch (e: Bad) { null } }
fun t22() { try { J.take("a") } catch (e: Bad) { "s" } }
fun t23() { try { J.nil() } catch (e: Bad) { return } }
// A value class that isn't its reference, and numbers, which convert.
fun values(c: Boolean) {
    t("i1") { i1(c) }; t("i2") { i2(c) }; t("i3") { i3(c) }; t("i4") { i4() }; t("i5") { i5() }; t("i6") { i6(c) }; t("i7") { i7(c) }; t("i8") { i8() }; t("i9") { i9() }
}
fun i1(c: Boolean) { if (c) J.nil() else VI(1) }
fun i2(c: Boolean) { if (c) J.other() else VN("a") }
fun i3(c: Boolean) { if (c) J.nil() else 1u }
fun i4() { try { J.nil() } catch (e: Bad) { VN(null) } }
fun i5() { try { J.other() } catch (e: Bad) { 1u } }
fun i6(c: Boolean) { if (c) J.num() else 1L }
fun i7(c: Boolean) { if (c) J.num() else 'c' }
fun i8() { try { J.num() } catch (e: Bad) { 1.5 } }
fun i9() { try { J.nil() } catch (e: Bad) { VI(1) } }
// The other branches' type, only where the call's bounds let its value be of it.
fun bounds(c: Boolean) {
    t("b1") { b1(c) }; t("b2") { b2(c) }; t("b3") { b3(c) }; t("b4") { b4(c) }; t("b5") { b5(c) }; t("b6") { b6() }; t("b10") { b10(c) }
    t("b7") { val x = if (c) J.number() else "x"; println(x) }
    t("b8") { val x = if (c) J.chars() else "x"; println(x) }
    t("b9") { val x: Any? = when { c -> J.run(); else -> Open() }; println(x) }
}
fun b1(c: Boolean) { if (c) J.number() else "x" }
fun b2(c: Boolean) { if (c) J.number() else 1 }
fun b3(c: Boolean) { if (c) J.chars() else "x" }
fun b4(c: Boolean) { if (c) J.run() else Open() }
fun b5(c: Boolean) { when (c) { true -> J.run(); false -> Final() } }
fun b10(c: Boolean) { if (c) J.lng() else 1L }
fun b6() { try { J.number() } catch (e: Bad) { "x" } }
fun main() {
    values(true); bounds(true)
    t("1") { one(true, 1) }; t("2") { two() }; t("3") { three() }; t("4") { four() }; t("5") { five() }; t("6") { six() }; t("7") { seven() }
    t("8") { eight(true) }; t("9") { nine(true) }; t("10") { ten(1) }; t("11") { eleven(1) }; t("12") { twelve() }; t("13") { thirteen() }; t("14") { fourteen() }
    t("15") { fifteen() }; t("16") { sixteen() }; t("17") { seventeen() }; t("18") { eighteen() }; t("19") { nineteen() }; t("22") { t22() }; t("23") { t23() }
}
