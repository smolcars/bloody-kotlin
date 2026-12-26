// REJECT: can be used only in back-ticks
annotation class `__`(val s: String)
@__("d") class A
fun main() {
    println(when (1) {
        1
            if true -> "one"
        else -> "other"
    })
}
