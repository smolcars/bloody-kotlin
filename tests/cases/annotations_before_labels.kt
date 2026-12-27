// Annotations before the label of a local declaration are the declaration's.
annotation class Mark(val n: Int = 0)

fun main() {
    @Mark first@ val a = 55
    @Mark(1) second@ fun f(): Int { return@second a + 1 }
    @Mark(2) third@ class C
    @Mark fourth@ val (b, c) = 1 to 2
    println("$a ${f()} $b $c")
    println(C::class.java.annotations.joinToString())
}
