// MESSAGES:
// A destructuring declaration uses the value, and a component for each of its names.
package p

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh data class New(val count: Int, val other: Int)
@OptIn(Fresh::class) fun make(): New = New(1, 2)

fun parts() { val (x, y) = make(); println(x + y) }
fun lambda(): (New) -> Unit = { (x, y) -> println(x + y) }
fun skipped() { val (_, y) = make(); println(y) }
