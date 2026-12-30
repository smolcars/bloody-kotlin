// Neither the standard library's forEach, which comes first, nor the member of Java takes these.
// CASE: a reference with three parameters
// REJECT: no function 'three' takes 1 arguments
fun three(a: String, b: Int, c: Int) { }
fun main() { val m = mapOf("a" to 1); m.forEach(::three) }
// CASE: a reference with three parameters, on a HashMap
// REJECT: no function 'three' takes 1 arguments
fun three(a: String, b: Int, c: Int) { }
fun main() { val m = mapOf("a" to 1); HashMap(m).forEach(::three) }
// CASE: a reference with another key
// REJECT: no function 'wrong' takes 1 arguments
fun wrong(a: Int, b: Int) { }
fun main() { val m = mapOf("a" to 1); m.forEach(::wrong) }
// CASE: a reference with no parameters
// REJECT: no function 'zero' takes 1 arguments
fun zero() { }
fun main() { val m = mapOf("a" to 1); m.forEach(::zero) }
// CASE: a reference with one parameter that is no entry
// REJECT: inferred type is Map.Entry<String, Int> but String was expected
fun str(a: String) { }
fun main() { val m = mapOf("a" to 1); m.forEach(::str) }
// CASE: overloads that don't fit
// REJECT: none of the 2 candidates for ::a fits
class E { fun a(e: Map.Entry<Int, Int>) { }; fun a(a: Int, b: Int) { } }
fun main() { val m = mapOf("a" to 1); m.forEach(E()::a) }
// CASE: a suspend function
// REJECT: ::sus is a suspend function
// REJECT: no function 'sus' takes 1 arguments
suspend fun sus(a: String, b: Int) { }
fun main() { val m = mapOf("a" to 1); m.forEach(::sus) }
// CASE: a private function
// REJECT: 'p'
class Hid { private fun p(a: String, b: Int) { } }
fun main() { val m = mapOf("a" to 1); m.forEach(Hid()::p) }
// CASE: a deprecated function
// REJECT: 'dep'
@Deprecated("x", level = DeprecationLevel.ERROR) fun dep(a: String, b: Int) { }
fun main() { val m = mapOf("a" to 1); m.forEach(::dep) }
// CASE: a name that isn't there
// REJECT: unresolved reference: nope
fun main() { val m = mapOf("a" to 1); m.forEach(::nope) }
// CASE: a map with stars
// REJECT: no function 'big' takes 1 arguments
fun big(a: CharSequence, b: Any) { }
fun main() { val m = mapOf("a" to 1); val s: Map<*, *> = m; s.forEach(::big) }
// CASE: a function value with another value
// REJECT: actual type is (String, String) -> Unit
fun main() { val m = mapOf("a" to 1); val v: (String, String) -> Unit = { a, b -> }; m.forEach(v) }
// CASE: a function value with a result
// REJECT: actual type is (String, Int) -> String
fun main() { val m = mapOf("a" to 1); val v: (String, Int) -> String = { a, b -> a }; m.forEach(v) }
// CASE: a value of no function type
// REJECT: actual type is Any
fun main() { val m = mapOf("a" to 1); val v: Any = m; m.forEach(v) }
// CASE: null
// REJECT: inferred type is Nothing?
fun main() { val m = mapOf("a" to 1); m.forEach(null) }
// CASE: a reference for a predicate
// REJECT: no function 'p' takes 1 arguments
fun p(a: Int, b: Int) = true
fun main() { val m = mapOf("a" to 1); mutableListOf(1).removeIf(::p) }
// CASE: ambiguous overloads
// REJECT: none of the 2 candidates for ::two fits
fun two(a: String, b: Any) { println("SA") }
fun two(a: Any, b: Int) { println("AI") }
fun main() { val m = mapOf("a" to 1); m.forEach(::two) }
// CASE: ambiguous generic overloads, on a HashMap
// REJECT: none of the 2 candidates for ::gen fits
fun <T> gen(a: T, b: Int) { println("TI") }
fun <T> gen(a: String, b: T) { println("ST") }
fun main() { val m = mapOf("a" to 1); HashMap(m).forEach(::gen) }
// CASE: overloads for an entry that are ambiguous, beside one that fits the member
// REJECT: ambiguous call: 2 candidates for 'f'
class S { fun f(e: Map.Entry<String, Any>) { }; fun f(e: Map.Entry<Any, Int>, n: Int = 1) { }; fun f(k: String, v: Int) { } }
fun main() { mapOf("a" to 1).forEach(S()::f) }
// CASE: an overload for an entry whose result can't be inferred, beside one that fits the member
// REJECT: cannot infer type for type parameter 'R'
fun <T, R> g(e: T): R? = null
fun g(k: String, v: Int) { println("kv") }
fun main() { mapOf("a" to 1).forEach(::g) }
// CASE: a deprecated overload for an entry
// REJECT: 'g' is deprecated
class A { @Deprecated("x", level = DeprecationLevel.ERROR) fun g(e: Any) { }; fun g(k: String, v: Int) { } }
fun main() { mapOf("a" to 1).forEach(A()::g) }
