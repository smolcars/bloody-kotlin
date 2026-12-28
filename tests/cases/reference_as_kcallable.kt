// CASE: of two functions
// NAMES:
fun over() = 1
fun over(x: Int) = 2
val function: kotlin.reflect.KCallable<*> = ::over
// CASE: of nothing
// NAMES:
val function: kotlin.reflect.KCallable<*> = ::missing
val member: kotlin.reflect.KCallable<*> = String::missing
// CASE: of a function or a property
fun one(x: Int) = x + 1
val two = 2
fun main() {
    val function: kotlin.reflect.KCallable<*> = ::one
    val property: kotlin.reflect.KCallable<*> = ::two
    println(function.name + property.name)
}
