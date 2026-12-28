// Java sources that name an inner class of a generic Kotlin class after a class that extends it or
// through another inner class. The outer class's type argument is that of the class before the dot.
// FILE: q/Outer.kt
package q

open class Outer<A>(var value: A) {
    inner class Inner {
        fun get(): A = value
        fun put(a: A) { value = a }
    }
    inner class Mid {
        inner class Deep { fun get(): A = value }
    }
}
open class KSub : Outer<String>("kotlin")
open class KGen<T>(value: T) : Outer<List<T>>(listOf(value))
// FILE: q/Generic.java
package q;
public class Generic<T> extends Outer<String> { public Generic() { super("generic"); } }
// FILE: q/Names.java
package q;
public class Names {
    // Generic is raw here, and so is Outer, although Generic extends an Outer<String>.
    public static Generic.Inner rawQualifier() { return new Generic<Integer>().new Inner(); }
    public static Generic<Integer>.Inner qualifier() { return new Generic<Integer>().new Inner(); }
    public static KSub.Inner sub() { return new KSub().new Inner(); }
    public static KSub.Mid.Deep deep() { return new KSub().new Mid().new Deep(); }
    public static KGen<Integer>.Inner given() { return new KGen<Integer>(8).new Inner(); }
    public static KGen.Inner raw() { return given(); }
}
// FILE: q/J.java
package q;
public class J extends Outer<String> {
    public J() { super("java"); }
    public Mid.Deep deep() { return new Mid().new Deep(); }
    public J.Inner own() { return new Inner(); }
}
// FILE: Main.kt
import q.*

fun main() {
    val sub: String = Names.sub().get()
    val deep: String = Names.deep().get()
    val given: List<Int> = Names.given().get()
    val raw: Any? = Names.raw().get()
    println("$sub ${deep.length} ${given[0] + 1} $raw")
    Names.rawQualifier().put(1)
    val qualifier: String = Names.qualifier().get()
    println(qualifier)
    val inherited: String = J().deep().get()
    val own: String = J().own().get()
    println("$inherited ${own.length}")
}
