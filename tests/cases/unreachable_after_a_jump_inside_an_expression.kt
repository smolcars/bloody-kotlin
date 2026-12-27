// MESSAGES: -Wextra
// Code after a jump in the middle of an expression: in an operand, in an argument, behind a safe
// call, and in a lambda that is called in place.
class Box(var value: Int)

fun stop(): Nothing = throw IllegalStateException()

fun compares(): Boolean {
    val same = 1 == (return true)
    println(same)
}

fun passes(): Int {
    println(maxOf(1, stop()))
    println("after")
}

fun runs(): Int {
    run { return 1 }
    println("after")
}

fun safely(box: Box?): Int {
    box?.also { throw IllegalStateException() }?.hashCode()
    println("after")
    return 1
}

fun safelyStops(box: Box?): Int {
    box?.let { stop() }
    println("after")
    return 1
}

fun inLoop(text: String): Int {
    for (c in text) {
        if (c == 'a') continue else break
        println(c)
    }
    while (true) {
        val length = (text as String?)?.length ?: break
        return length
        println(length)
    }
    return 0
}

fun main() {}
