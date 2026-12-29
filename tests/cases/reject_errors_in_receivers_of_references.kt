// REJECT: no function '<init>' takes 0 arguments
// The receiver of a reference has errors of its own, also where the reference is an argument
class C(val a: Int) {
    fun m() = a
}

fun <T> id(x: T): T = x

fun f() {
    id(C()::a)
    listOf(C()::a)
    "a" to C()::m
    val x: () -> Int = id(C()::m)
}
