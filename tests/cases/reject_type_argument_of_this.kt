// REJECT: 5:16: unresolved or unsupported type: X
// `this` can't be called here, but kotlinc also reports the type argument.
class C {
    fun f() {
        println(Unit<Int>)
        this@C<X>::f
    }
}

fun main() = C().f()
