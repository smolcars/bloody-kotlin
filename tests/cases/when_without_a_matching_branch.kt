// The library was compiled before the program's classes had K2 and B.
// FILE: lib/s.kt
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
fun attempt(name: String, f: () -> Any?) {
    try {
        f()
        println("$name: no exception")
    } catch (e: NoWhenBranchMatchedException) {
        println("$name: ${e.message}")
    }
}

fun main() {
    attempt("sealedExpr") { sealedExpr(K2()) }
    attempt("sealedStmt") { sealedStmt(K2()) }
    attempt("nullable") { nullable(K2()) }
    attempt("enumExpr") { enumExpr(E.B) }
    attempt("bound") { bound(K2()) }
}
