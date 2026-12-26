// An if without else that ends a try is a statement where the try ends a
// branch of the last if of a lambda that returns Unit.
inline fun <T> locked(f: () -> T): T = f()
fun launch(f: () -> Unit) = f()
fun text(): String { print("text "); return "x" }
fun fail(b: Boolean) { if (b) throw Exception() }

fun test(a: Boolean, b: Boolean) {
    launch { if (a) { try { if (b) print("in ") } catch (e: Exception) { text() } } else print("else ") }
    launch { locked { if (a) { try { if (b) print("in ") } catch (e: Exception) { text() } } else print("else ") } }
    launch { if (a) { try { fail(b); text() } catch (e: Exception) { if (a) text() } } else if (b) text() else 1 }
    val f: () -> Unit = { if (a) { try { if (b) text() } finally { print("end ") } } else text() }
    f()
    println()
}

fun main() {
    for (a in listOf(true, false)) for (b in listOf(true, false)) test(a, b)
}
