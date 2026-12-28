// CASE: ambiguous assign op writes nothing
// NAMES: -Wextra
class C
operator fun C.plus(a: Any): C = this
operator fun C.plusAssign(a: Any) {}
fun f() {
    var c1 = C()
    c1 += ""
}
// CASE: lateinit member extension assigned in a constructor
// NAMES:
class B {
    lateinit var Any.x9: String
    constructor(arg: String) {
        x9 = arg
    }
}
// CASE: safe assignment: no senseless comparison
// NAMES:
// OTHER COLUMNS: Main.kt:3:8 Main.kt:5:8
class K { var x = 0 }
fun f(k: K, n: K?) {
    k?.x = 1
    n?.x = 2
    k?.x++
}
