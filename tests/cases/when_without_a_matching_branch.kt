// The library was compiled before the program's classes had K2 and B.
// FILE: hidden/s.kt
sealed interface S
class K : S
enum class E { A }
// FILE: lib/app.kt
fun sealedExpr(s: S): String = when (s) { is K -> "K" }
fun sealedStmt(s: S) { when (s) { is K -> println("K") } }
fun nullable(s: S?): String = when (s) { is K -> "K"; null -> "null" }
fun enumExpr(e: E): String = when (e) { E.A -> "A" }
fun bound(s: S): String = when (val x = s) { is K -> x.toString() }
// FILE: s.kt
sealed interface S
class K : S
class K2 : S { override fun toString() = "K2" }
enum class E { A, B }
// FILE: Main.kt
// shortcut: calls the library by reflection, as our compiler doesn't find S, which only the sources of this module still have.
val library = Class.forName("AppKt").methods.associateBy { it.name }

fun attempt(name: String, argument: Any) {
    try {
        library.getValue(name).invoke(null, argument)
        println("$name: no exception")
    } catch (e: java.lang.reflect.InvocationTargetException) {
        println("$name: ${e.cause}")
    }
}

fun main() {
    attempt("sealedExpr", K2())
    attempt("sealedStmt", K2())
    attempt("nullable", K2())
    attempt("enumExpr", E.B)
    attempt("bound", K2())
}
