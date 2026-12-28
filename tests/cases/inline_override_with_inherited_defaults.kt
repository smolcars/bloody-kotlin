// UNSUPPORTED: calling inline function 'f' with inherited default values isn't supported in the module that declares it
interface I { fun f(a: Int, g: () -> Any? = { a }): Any? }

class C : I {
    @Suppress("NOT_YET_SUPPORTED_IN_INLINE", "OVERRIDE_BY_INLINE")
    override inline fun f(a: Int, g: () -> Any?): Any? = g()
}

fun main() {
    println(C().f(1) { 2 })
    println(C().f(1))
}
