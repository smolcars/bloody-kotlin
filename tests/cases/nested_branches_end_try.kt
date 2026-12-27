fun quit(n: Int): Nothing = throw IllegalStateException("q$n")
fun <T> id(t: T): T = t
var g = 0
fun whenAfterElse(n: Int) {
    try {
        if (n > 5) quit(1) else when (n) { 1 -> id(3); 2 -> println("two") }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun whenEnds(n: Int) {
    try {
        when (n) { 1 -> id(3); 2 -> println("two") }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun assigns(n: Int) {
    try {
        if (n > 0) { g = n } else { id(3) }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun assignsInElse(n: Int) {
    try {
        if (n > 0) { id(3) } else { g = n }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun semicolon(n: Int) {
    try {
        if (n > 0) { id(3) } else ;
    } catch (e: Exception) {
        println(e.message)
    }
}

fun elseIfs(n: Int) {
    try {
        if (n > 0) { id(3) } else if (n < -3) quit(2) else if (n == 0) { g++ }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun loop(n: Int) {
    try {
        if (n > 0) { id(3) } else { for (i in 0..1) id(i) }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun declares(n: Int) {
    try {
        if (n > 0) { id(3) } else { val q = 3 }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun ifEndsWhen(n: Int) {
    try {
        when { n > 0 -> { id(3) }; else -> if (n == 0) id("x") }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun nestedTry(n: Int) {
    try {
        when { n > 0 -> { id(3) }; else -> try { if (n == 0) id("x") else if (n == -1) quit(4) } catch (e: Error) { if (n == 0) quit(1) else if (n == 3) id(1) } }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun whileLoop(n: Int) {
    try {
        if (n > 0) { id(3) } else { while (n > 3) id(2) }
    } catch (e: Exception) {
        if (n > 0) { id(3) } else { fun loc() {} }
    }
}

fun declaresClass(n: Int) {
    try {
        if (n > 0) { id(3) } else { g += 2 }
    } catch (e: Exception) {
        if (n > 0) quit(3) else { class L }
    }
}

enum class E { A, B, C }
fun exhaustiveWhen(n: E) {
    try {
        if (n == E.A) id(3) else when (n) { E.A -> id(1); E.B -> id(2); E.C -> { g = 9 } }
    } catch (e: Exception) {
        println(e.message)
    }
}

fun arrayElement(n: E, a: IntArray) {
    try {
        if (n == E.A) id(3) else if (n == E.B) a[0] = 3 else a[0]++
    } catch (e: Exception) {
        println(e.message)
    }
}

class Refused : Exception()

fun returnsFromCatch(a: Boolean, b: Boolean): List<Int> {
    val out = mutableListOf<Int>()
    try {
        listOf(1).forEach { x -> if (x > 0 && !b) throw Refused() }
    } catch (e: Refused) {
        if (a) {
            if (b) { quit(1) } else { println("again"); return returnsFromCatch(false, b) }
        } else if (!b) {
            out.add(1)
        }
    } catch (t: Throwable) {
        if (a) { println("t"); quit(2) } else if (!b) { out.add(2) }
    }
    return out
}

fun main() {
    println(returnsFromCatch(true, false))
    for (n in -4..6) { whenAfterElse(n); whenEnds(n); assigns(n); assignsInElse(n); semicolon(n); elseIfs(n); loop(n); declares(n); ifEndsWhen(n); nestedTry(n); whileLoop(n); declaresClass(n) }
    for (e in E.entries) { exhaustiveWhen(e); val a = IntArray(1); arrayElement(e, a); println(a[0]) }
    println(g)
}
