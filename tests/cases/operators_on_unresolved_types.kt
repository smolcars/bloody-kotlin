// REJECT: unresolved reference: V
// OTHER LINES: JetBrains' reports more that follows from the first errors
// Every kind of operator on values whose types are missing: refused, not a crash.
fun use(): String {
    val a = V(1)
    val b = V(2)
    val c = a + b - a * 3
    val d = -c
    val e = !d
    var f = a
    f++
    val g = a[1] + a("xy")
    val h = 3 in a
    val i = a < b
    val (j, k) = b
    var sum = 0
    for (v in a..b) sum += v.x
    val grid = Grid()
    grid[1] = "one"
    val acc = Acc()
    acc += 2
    val m by twice(4)
    val n = "ab" * 2
    val o = b / 2
    return "$c $d $e $f $g $h $i $j ${k.length} $sum ${grid[1].length} ${acc.total} ${m + 1} ${n.length} ${o.x}"
}
