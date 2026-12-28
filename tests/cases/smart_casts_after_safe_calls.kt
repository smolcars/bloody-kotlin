// After a safe call or a safe assignment a variable that its arguments assign has what its types with and without the call have in common.
class Box(var x: Int) { fun f(i: Int) {}; fun g(b: () -> Unit) { b() } }
open class A(i: Int)
fun call(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.f(if (c) { s = "xy"; 1 } else 2); println(s.length) }
fun assignment(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.x = if (c) { s = "xyz"; 1 } else 2; println(s.length) }
fun lambda(first: String?, p: Box?) { var s = first; if (s == null) return; p?.g { s = "wxyz" }; println(s.length) }
fun jump(first: String?, p: Box?, c: Boolean) { var s = first; if (s == null) return; p?.f(if (c) { s = null; return } else 2); println(s.length) }
fun jumpOfArgument(first: String?, p: Box?) { var s = first; if (s == null) return; p?.f(run { s = null; return }); println(s.length) }
fun notNull(first: String?, p: Box?) { var s = first; requireNotNull(p).f(if (p.x > 0) { s = "a"; 1 } else { s = "bc"; 2 }); println(s.length) }
fun receiver(first: Box?) { var p = first; p?.x = run { p = Box(1); 2 }; println(p?.x) }
fun superArgument(first: String?, c: Boolean) { var s = first; if (s == null) return; object : A(if (c) { 1 } else 2) {}; println(s.length) }
fun main() {
    for (p in listOf(Box(0), null)) for (c in listOf(true, false)) { call("a", p, c); assignment("a", p, c); lambda("a", p); jump("ab", p, c); jumpOfArgument("abc", p); superArgument("abcd", c) }
    notNull(null, Box(0)); notNull(null, Box(1)); receiver(Box(5)); receiver(null)
}
