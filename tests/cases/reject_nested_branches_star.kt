// REJECT: cannot infer type for type parameter 'T'
// A star in the expected type says nothing of the calls in an if that is a
// branch, nor do the outer branches then.
interface Promise<T>
fun <T> make(): Promise<T> = object : Promise<T> {}
fun f(x: Int, p: Promise<String>): Promise<*> =
    if (x == 0) p else { if (x == 3) make() else make() }

fun main() {}
