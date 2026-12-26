// REJECT: Main.kt:10:10: cannot infer type for type parameter 'U'
// A raw type's generic method keeps its type parameter, but none of its
// types has it. On a raw receiver it is its bound, on one that inherits
// from a raw type only a written type argument gives it.
// FILE: lib/k.kt
package k
interface I<T> { fun <U> gen(u: U, t: T): U }
// FILE: lib/j/Raw.java
package j;
public interface Raw extends k.I { static k.I self(k.I i) { return i; } }
// FILE: Main.kt
fun use(r: j.Raw) {
    val raw = j.Raw.self(r)
    raw.gen("a", null)
    raw.gen<Int>("a", null)
    r.gen<Int>("a", null)

    r.gen("a", null)
}
fun main() {}
