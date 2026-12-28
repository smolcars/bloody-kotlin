// REJECT: public-API inline function cannot access non-public-API function 'hidden'
// The return type isn't written, so the body is checked before the default value.
private fun hidden() = 1

inline fun shown(count: Int = hidden()) = count

fun main() {
    println(shown(2))
}
