import java.util.concurrent.Executor
fun use(a: Any?) {}
fun loops(e: Executor, n: Int) {
    var i = 0
    while (i < n) {
        e.execute { use(i) }
        i++
    }
    var j = 0
    for (k in 0..n) {
        j = k
        e.execute { use(j) }
    }
    var b = 0
    if (n > 0) { e.execute { use(b) } } else { b = 1 }
    var t = 0
    try { e.execute { use(t) } } catch (x: Exception) { t = 2 } finally { }
    var w = 0
    when (n) { 1 -> e.execute { use(w) }; 2 -> w = 3; else -> {} }
    var o = 0
    val obj = object { fun f() { e.execute { use(o) } } }
    o = 1
    var f: () -> Unit = {}
    e.execute { f() }
    f = {}
    var lf = 0
    fun g() { lf = 1 }
    e.execute { use(lf) }
    var named = 0
    e.execute({ use(named) })
    named = 2
    var later = 0
    e.execute { use(later) }
    val r = Runnable { later = 4 }
    var pre = 0
    e.execute { e.execute { pre = 1 }; use(pre) }
    var unused = 0
    e.execute(Runnable { use(unused) })
    unused = 1
    var before = 0
    before = 1
    e.execute { use(before) }
    var own = 0
    e.execute { own = 1; use(own) }
    val v = 0
    e.execute { use(v) }
}
class Runner { fun run(f: () -> Unit) = f() }
fun custom(r: Runner) {
    var x = 0
    r.run { use(x) }
    x = 1
}
// NAMES: -Wextra
// ONLY JETBRAINS: Main.kt:15:48: warning: ASSIGNED_VALUE_IS_NEVER_READ
// ONLY JETBRAINS: Main.kt:19:48: warning: ASSIGNED_VALUE_IS_NEVER_READ
// ONLY JETBRAINS: Main.kt:43:15: warning: VARIABLE_INITIALIZER_IS_REDUNDANT
