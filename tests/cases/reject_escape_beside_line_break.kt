// REJECT: illegal escape
annotation class An(val s: String)
@An("\d") class A
fun main() {
    println(when (1) {
        1
            if true -> "one"
        else -> "other"
    })
}
