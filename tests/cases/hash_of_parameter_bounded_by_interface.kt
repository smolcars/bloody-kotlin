// The hash code of a value whose type is a type parameter bounded by an interface, in a data class and in value classes: a call of hashCode() goes by java.lang.Object.
interface Own
class One : Own { override fun hashCode() = 7 }
data class Library<T : List<Int>>(val own: T)
data class Recursive<T : Comparable<T>>(val own: T)
data class Program<T : Own>(val own: T)
data class Nullable<T : Own?>(val own: T)
data class Through<A : B, B : Own>(val own: A)
data class Both<T>(val own: T) where T : Own, T : Any
data class Function<T : (Int) -> Int>(val own: T)
data class ClassBound<T : One>(val own: T)
data class Inside<T : Own>(val own: List<T>, val other: T?)
@JvmInline value class Value<T : Own>(val own: T)
@JvmInline value class NullableValue<T : Own?>(val own: T)
fun main() {
    println(Library(listOf(1)).hashCode() == listOf(1).hashCode())
    println(Recursive("a").hashCode() == "a".hashCode())
    println(Program(One()).hashCode())
    println(Nullable<Own?>(null).hashCode() + Nullable(One()).hashCode())
    println(Through<One, Own>(One()).hashCode())
    println(Both(One()).hashCode())
    val f = { i: Int -> i }
    println(Function(f).hashCode() == f.hashCode())
    println(ClassBound(One()).hashCode())
    println(Inside(listOf(One()), One()).hashCode())
    println(Value(One()).hashCode())
    println(NullableValue<Own?>(null).hashCode() + NullableValue(One()).hashCode())
}
