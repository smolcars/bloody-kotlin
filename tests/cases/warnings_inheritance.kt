// CASE: final class nested in an interface
// NAMES:
interface I {
    final class Nested
}
// CASE: type arguments of a super qualifier that isn't a supertype
// NAMES:
// OTHER COLUMNS: Main.kt:4:15
interface G<T> { fun foo() {} }
class CG : G<Int> {
    fun test() {
        super<G<Int>>.foo()
        super<G<E>>.foo()
    }
}
// CASE: cast of a value a val safe-casts and isn't null
// NAMES:
interface S { val foo: Int }
fun g(a: Any?): Int {
    val c = a as? S
    if (c != null) {
        println(a as S)
        val x = a as S
        return a.foo + x.foo
    }
    return 0
}
// CASE: no safe call warning on super, an error
// NAMES:
// OTHER COLUMNS: Main.kt:3:22
open class A { fun f() {} }
class B : A() {
    fun g() { super?.f() }
}
// CASE: a fun interface's SAM constructor beats a less specific function of its name
// NAMES:
fun interface Foo<T> { fun get(): T }
fun <T> Foo(value: T): T = value
fun <T> consume(t: T) {}
fun test() {
    consume<Foo<String>>(Foo { "" })
    consume<() -> String>(Foo { "" })
}
// CASE: abstract tailrec
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
abstract class H {
    abstract tailrec fun f(x: Int)
    open tailrec fun g(x: Int) { g(x) }
}
interface I { tailrec fun h(x: Int) }
// CASE: unchecked cast fixed supertype arg
// NAMES:
// ONLY JETBRAINS: Main.kt:6:7: warning: UNCHECKED_CAST
interface KI<K>
interface KTest<K> : KI<String>
interface KSame<K> : KI<K>
fun m(z: KI<String>) {
    z as KTest<Int>
    z as KSame<String>
}
