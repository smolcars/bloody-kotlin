// FILE: J.java
public class J {
 public static <T> T nil() {return null;}
 public static <T> T other() {return (T) new Object();}
 public static <T> T take(T a) {return null;}
 public static String str() {return null;}
}
// FILE: Main.kt
// A branch's unused value is checked for null and cast to the branches' type.
fun t(n: String, f: () -> Unit) { try { f(); println("$n ok") } catch (e: Throwable) { println("$n ${e.javaClass.name} ${if (e is NullPointerException) e.message else ""}") } }
class Bad : RuntimeException()
@JvmInline value class V(val s: String)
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
fun main() {
    t("1") { one(true, 1) }; t("2") { two() }; t("3") { three() }; t("4") { four() }; t("5") { five() }; t("6") { six() }; t("7") { seven() }
    t("8") { eight(true) }; t("9") { nine(true) }; t("10") { ten(1) }; t("11") { eleven(1) }; t("12") { twelve() }; t("13") { thirteen() }; t("14") { fourteen() }
    t("15") { fifteen() }; t("16") { sixteen() }; t("17") { seventeen() }; t("18") { eighteen() }; t("19") { nineteen() }; t("22") { t22() }; t("23") { t23() }
}
