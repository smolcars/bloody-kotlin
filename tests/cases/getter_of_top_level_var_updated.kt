// += and ++ of a top-level var without a setter of its own read its getter.
var n = 1
    get() = field + 10
private var s = "a"
    get() = "<$field>"
var set = 1
    set(v) { field = v * 2 }
@JvmInline value class V(val i: Int) { operator fun inc() = V(i + 1); operator fun plus(o: Int) = V(i + o) }
var v = V(1)
    get() = V(field.i * 2)
fun main() {
    n += 1
    println(n)
    val post = n++
    println("$post $n")
    val pre = ++n
    println("$pre $n")
    s += "b"
    println(s)
    set += 1
    set++
    println(set)
    val old = v++
    v += 3
    println("$old $v ${++v}")
}
