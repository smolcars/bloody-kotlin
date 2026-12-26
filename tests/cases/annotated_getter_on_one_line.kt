// An extension property's getter on its line, annotated, after a property
// without a type.
// FILE: Main.kt
val List<Int>.total @JvmName("total") get() = sum()
val String?.shown @JvmName("shown") get() = "<$this>"
var StringBuilder.last @JvmName("lastOf") get() = get(length - 1)
    @JvmName("putLast") set(c) { setCharAt(length - 1, c) }

fun main() {
    println(listOf(1, 2).total)
    println(null.shown)
    val b = StringBuilder("ab")
    b.last = 'z'
    println("$b ${b.last}")
    println(Class.forName("MainKt").declaredMethods.map { it.name }.sorted())
}
