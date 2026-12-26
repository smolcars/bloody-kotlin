// REJECT: 'put' overrides nothing
// A Java class extends I without type arguments: T is its bound, Any?, so
// put takes null and an override can't refuse it.
// FILE: lib/k.kt
package k
interface I<T> { fun put(x: T): Any? }
// FILE: lib/j/Raw.java
package j;
public abstract class Raw implements k.I { }
// FILE: Main.kt
abstract class A : j.Raw() {
    override fun put(x: Any): Any? = x
}
fun main() {}
