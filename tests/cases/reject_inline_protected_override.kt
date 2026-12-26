// REJECT: protected function call from public-API inline function is prohibited: 'name'
open class Base {
    protected open fun name() = "base"
}

class Derived : Base() {
    // Without a modifier it is protected as the one that it overrides.
    override fun name() = "derived"

    inline fun show() = name()
}

fun main() {
    println(Derived().show())
}
