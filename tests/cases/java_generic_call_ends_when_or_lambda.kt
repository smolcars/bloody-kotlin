// FILE: J.java
public class J {
 public static <T> T nil() {return null;}
 public static <T> T other() {return (T) new Object();}
 public static <T> T take(T a) {return null;}
 public static String str() {return null;}
}
// FILE: Main.kt
// A when that isn't exhaustive gives its branches' calls no type to check for null, and a
// lambda that returns Unit gives those of an if or when that ends it a Unit, but not a try's.
fun t(n: String, f: () -> Unit) { try { f(); println("$n ok") } catch (e: Throwable) { println("$n ${e.javaClass.name} ${if (e is NullPointerException) e.message else ""}") } }
class Bad : RuntimeException()
fun a1() { when (1) { 1 -> J.nil(); 2 -> "s" } }
fun a2() { when (1) { 1 -> J.nil(); 2 -> 1 } }
fun a3() { when (1) { 1 -> J.nil(); 2 -> throw Bad() } }
fun a4() { when (1) { 1 -> J.other(); 2 -> "s" } }
fun a5() { when (1) { 1 -> J.other(); 2 -> 1 } }
fun a7() { when (1) { 1 -> J.nil(); else -> throw Bad() } }
fun a8(b: Boolean) { when (b) { true -> J.nil(); false -> "s" } }
fun a9() { when (1) { 1 -> try { J.nil() } catch (e: Bad) { "s" }; 2 -> "s" } }
fun b0() { when (1) { 1 -> if (System.nanoTime() != 0L) J.nil() else "a"; 2 -> "s" } }
fun b1() { when (1) { 1 -> when (2) { 2 -> J.nil(); else -> 1 }; 2 -> 1 } }
val c1: () -> Unit = { try { J.nil() } catch (e: Bad) { "s" } }
val c2: () -> Unit = { try { J.nil() } catch (e: Bad) { 1 } }
val c3: () -> Unit = { try { J.nil() } catch (e: Bad) { throw e } }
val c4: () -> Unit = { try { J.other() } catch (e: Bad) { "s" } }
val c5: () -> Unit = { try { J.other() } catch (e: Bad) { 1 } }
val c6: () -> Unit = { try { throw Bad() } catch (e: Bad) { J.nil() } }
val c7: () -> Unit = { try { error("") } catch (e: Exception) { J.nil() } }
val c8: () -> Unit = { try { "a"; throw Bad() } catch (e: Bad) { "s" } catch (e: Exception) { J.nil() } }
val c9: () -> Unit = { try { J.nil() } catch (e: Bad) { } }
val d1: () -> Unit = { try { try { J.nil() } catch (e: Bad) { "s" } } catch (e: Bad) { "s" } }
val d3: () -> Unit = { if (System.nanoTime() != 0L) try { J.nil() } catch (e: Bad) { "s" } else "a" }
val d4: () -> Unit = { when (1) { 1 -> try { J.nil() } catch (e: Bad) { "s" }; else -> "a" } }
val d5: () -> Unit = { when (1) { 1 -> J.nil(); 2 -> "a" } }
val d6: () -> Unit = { if (System.nanoTime() != 0L) J.nil() else "a" }
val d7: () -> Unit = { try { J.nil() } catch (e: Bad) { null } }
val d8: () -> Unit = { try { J.nil() } catch (e: Bad) { println() } }
val d9: () -> Unit = { try { J.nil() } catch (e: Bad) { "s" } finally { print("") } }
fun e1() { listOf(1).forEach { try { J.nil() } catch (e: Bad) { "s" } } }
fun e2() { listOf(1).forEach { if (it == 1) J.nil() else "s" } }
fun e3() { run<Unit> { try { J.nil() } catch (e: Bad) { 1 } } }
val e4: () -> Unit = { println(); try { J.nil() } catch (e: Bad) { "s" } }
val e5 = fun() { try { J.nil() } catch (e: Bad) { "s" } }
val e6: () -> Unit = l@{ if (System.nanoTime() == 0L) return@l; try { J.nil() } catch (e: Bad) { "s" } }
fun main() {
    t("a1") { a1() }; t("a2") { a2() }; t("a3") { a3() }; t("a4") { a4() }; t("a5") { a5() }; t("a7") { a7() }; t("a8") { a8(true) }; t("a9") { a9() }; t("b0") { b0() }; t("b1") { b1() }
    t("c1", c1); t("c2", c2); t("c3", c3); t("c4", c4); t("c5", c5); t("c6", c6); t("c7", c7); t("c8", c8); t("c9", c9)
    t("d1", d1); t("d3", d3); t("d4", d4); t("d5", d5); t("d6", d6); t("d7", d7); t("d8", d8); t("d9", d9); t("e1") { e1() }; t("e2") { e2() }; t("e3") { e3() }; t("e4", e4); t("e5", e5); t("e6", e6)
}
