// MESSAGES:
// An assignment with an operator, a loop or a destructuring declaration uses what the code names, once each.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh data class New(var count: Int, val other: Int) {
    operator fun get(i: Int) = i
    operator fun set(i: Int, v: Int) {}
}
@OptIn(Fresh::class) fun make(): New = New(1, 2)
@Fresh class Many { operator fun iterator(): Iterator<Int> = listOf(1).iterator() }
@OptIn(Fresh::class) fun many(): Many = Many()

fun unsigned(a: UIntArray) { a[0] += 1u; a[0]++ }
fun member() { make().count += 1; make().count++ }
fun index() { make()[0] += 1; make()[0]++ }
fun loop() { for (i in many()) println(i) }
