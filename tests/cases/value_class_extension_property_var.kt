// A member extension var on a Result, whose accessors override generic ones and so take it boxed,
// under a value of one slot or two.
import Longs.long
import Ints.int
interface HasLong<T> { var T.long: Long }
interface HasInt<T> { var T.int: Int }
object Longs : HasLong<Result<Int>> {
    var held = 1L
    override var Result<Int>.long: Long
        get() { println("get $this"); return held }
        set(v) { println("set $this $v"); held = v }
}
object Ints : HasInt<Result<Int>> {
    var held = 1
    override var Result<Int>.int: Int
        get() { println("get $this"); return held }
        set(v) { println("set $this $v"); held = v }
}
fun main() {
    val r = Result.success(1)
    r.long = 42L
    r.long += 10
    println(r.long++)
    println(++r.long)
    r.int = 42
    r.int += 10
    println(r.int--)
    println(--r.int)
    with(Longs) { r.long -= 2; println(r.long) }
}
