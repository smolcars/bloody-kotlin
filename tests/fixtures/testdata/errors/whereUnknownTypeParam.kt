// The message names the parameter that doesn't exist, not one that does.
fun <T> f(x: T, y: T) where T : Any, U : Any {} // ERROR 'U' does not refer to a type parameter
