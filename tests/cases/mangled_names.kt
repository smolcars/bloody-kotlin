// FILE: constraints.kt
package androidx.compose.ui.unit

@JvmInline value class Constraints(val value: Long)
// FILE: main.kt
// The hash in the names of functions with value classes in their types.
import androidx.compose.ui.unit.Constraints

@JvmInline value class Code(val code: Int) {
    fun plus(other: Code): Code = Code(code + other.code)
}
@JvmInline value class Name(val name: String)

object Functions {
    fun take(c: Code) = 1
    fun takeNullable(c: Code?) = 2
    // As a class over a non-null reference is unboxed when null too, unlike one over a primitive.
    fun takeNullable(n: Name?) = 3
    fun give(): Code = Code(4)
    fun several(c: Code, n: Name, i: Int) = 5
    // As MeasurePolicy.measure of Compose.
    fun measure(measurable: Any, other: Any, constraints: Constraints) = 6
}

fun main() {
    for (of in listOf(Functions::class.java, Code::class.java)) {
        val names = of.declaredMethods.map { method -> "${method.name}(${method.parameterTypes.joinToString { it.name }}): ${method.returnType.name}" }
        println(names.filter { "-impl" !in it || "plus" in it }.sorted().joinToString("\n"))
    }
}
