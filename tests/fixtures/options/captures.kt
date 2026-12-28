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
        j = k; e.execute { use(j) }
    }
}

class Runner { fun run(f: () -> Unit) = f() }
fun custom(r: Runner) {
    var x = 0
    r.run { use(x) }
    x = 1
}
