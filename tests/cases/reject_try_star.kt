// REJECT: cannot infer type for type parameter 'T'
// A star in the expected type says nothing of the calls in a try, nor do the
// other blocks then.
interface Promise<T>
fun <T> make(): Promise<T> = object : Promise<T> {}
fun f(p: Promise<String>): Promise<*> =
    try { make() } catch (e: Exception) { p }

fun main() {}
