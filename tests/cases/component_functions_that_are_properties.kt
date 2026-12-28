// NAMES:
// ONLY OURS: Main.kt:8:5: NOT_FUNCTION_AS_OPERATOR
// ONLY OURS: Main.kt:8:5: NOT_FUNCTION_AS_OPERATOR
// ONLY JETBRAINS: Main.kt:8:10: NOT_FUNCTION_AS_OPERATOR
// ONLY JETBRAINS: Main.kt:8:14: NOT_FUNCTION_AS_OPERATOR
class I
operator fun I.invoke(): E = E()
class E
val E.component1: I get() = I()
val E.component2: I get() = I()
fun f(e: E) {
    val [x, y] = e
    val (x2, y2) = e
}
