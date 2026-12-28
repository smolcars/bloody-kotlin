// A hidden property still implements an interface's, and is still delegated, copied and destructured. Only code that
// names it doesn't find it. It can be imported, too.
import O.imported

object O {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val imported = 1
}

interface I { val x: Int }

open class Base {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int = 1
}

class C : Base(), I

interface Named {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val name: String
    val shown: String
}

class Impl : Named {
    @Deprecated("", level = DeprecationLevel.HIDDEN) override val name = "impl"
    override val shown get() = "shown"
}

class By(n: Named) : Named by n

abstract class Chars(@Deprecated("", level = DeprecationLevel.HIDDEN) final override val length: Int) : CharSequence

class Three : Chars(3) {
    override fun get(index: Int) = 'x'
    override fun subSequence(startIndex: Int, endIndex: Int) = "xxx".subSequence(startIndex, endIndex)
}

data class D(@Deprecated("", level = DeprecationLevel.HIDDEN) val n: Int, val s: String)

fun main() {
    val i: I = C()
    println(i.x)
    println(By(Impl()).shown)
    println(By(Impl()).javaClass.getMethod("getName").invoke(By(Impl())))
    println((Three() as CharSequence).length)
    val d = D(1, "a").copy(n = 2)
    val (n, s) = d
    println("$d $n $s ${d == D(2, "a")}")
}
