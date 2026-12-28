// MESSAGES:
// Each use of what needs an opt-in is reported, also when a line has several.
package p

fun first(values: UIntArray): UInt = values.first()
fun sum(vararg values: UInt): UInt = values.sum() + first(uintArrayOf(1u)) + sum(*uintArrayOf(2u))

@RequiresOptIn(level = RequiresOptIn.Level.WARNING)
annotation class Fresh

@Fresh class New
@OptIn(Fresh::class) fun make(): New = New()
fun news(a: New, b: New): List<New> = listOf(New(), a, b, make())
fun types(a: Map<String, List<New?>>, b: (New) -> Unit, c: (Int) -> List<New>): Array<New> = arrayOf()

fun main() {
    println(sum(1u, 2u) + first(uintArrayOf(3u)))
}
