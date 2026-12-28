// A for loop takes a range by its smart cast even if that isn't stable, as it reads the range once.
import lib.*
class Own { var a: Any? = listOf(1); var l: List<Int>? = listOf(2); val o: List<Int>? get() = listOf(3); var it: Iterable<Int> = listOf(4); var s: Any = "st"; var r: Any = 1..2; var arr: Any = arrayOf(1); var nn: Collection<Int>? = null; var q: Own? = null; var ch: ClosedRange<Int>? = 1..2; var m: Map<Int, Int>? = mapOf(1 to 2) }
var top: List<Int>? = listOf(5)
fun run1(f: () -> Unit) = f()
class My { var n = 0; operator fun iterator() = listOf(n).iterator() }
var my: My? = My()
fun a2(x: Own) { if (x.o != null) for (e in x.o) println(e + 1) }
fun a3(x: Own) { if (x.it is List<Int>) for (e in x.it) println(e + 1) }
fun a7() { if (top != null) for (e in top) println(e) }
fun a8() { var l: List<Int>? = listOf(6); run1 { l = null }; l = listOf(7); if (l != null) for (e in l) println(e) }
fun a9() { var l: List<Int>? = listOf(6); run1 { if (l != null) for (e in l) println(e) }; l = null }
fun b1() { if (my != null) for (e in my) println(e) }
fun b3(x: Own) { if (x.nn == null) return; for (e in x.nn) println(e) }
fun b5(x: Own) { if (x.l != null) for (e in (x.l)) println(e) }
fun b8(x: Own) { if (x.l == null) return; println("l"); for (e in x.l) println(e) }
fun b9(x: Own) { if (x.m != null) for ((k, v) in x.m) println(k + v) }
fun c1(x: Own) { for (e in x.l ?: return) println(e) }
fun c2(x: Own) { with(x) { if (l != null) for (e in l) println(e) } }
fun c3(x: Own?) { if (x?.l != null) for (e in x.l) println(e) }
fun main() { library(); val x = Own(); a2(x); a3(x); a7(); a8(); a9(); b1(); b3(x); b5(x); b8(x); b9(x); c1(x); c2(x); c3(x) }
fun l1(f: File) { if (f.users.isNullOrEmpty()) return; for (u in f.users) println(u.id) }
fun l2(f: File) { if (f.users == null) return; for (u in f.users) println(u.id) }
fun l3(f: File) { if (f.list == null) return; for (u in f.list) println(u.id) }
fun l4(f: File) { if (f.ints == null) return; for (u in f.ints) println(u) }
fun l5(f: File) { if (f.final == null) return; for (u in f.final) println(u.id) }
fun l6(f: File) { if (f.out == null) return; for (u in f.out) println(u.id) }
fun l7(f: File) { if (f.map == null) return; for ((k, v) in f.map) println(k + v.id) }
fun l8(f: File) { if (f.s == null) return; for (c in f.s) println(c) }
fun lb6(f: File) { f.users!!; for (u in f.users) println(u.id) }
fun library() { val f = File(); f.users = arrayOf(User("a")); f.list = listOf(User("l")); f.ints = intArrayOf(1); f.out = f.users; f.map = mapOf("k" to User("m")); l1(f); l2(f); l3(f); l4(f); l5(f); l6(f); l7(f); l8(f); lb6(f) }
// FILE: lib/Lib.kt
package lib
class User(val id: String)
open class File { var users: Array<User>? = null; var list: List<User>? = null; var ints: IntArray? = null; val final: Array<User>? = arrayOf(User("f")); var out: Array<out User>? = null; var map: Map<String, User>? = null; var s: String? = "ab" }
