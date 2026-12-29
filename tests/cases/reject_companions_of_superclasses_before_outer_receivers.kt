// CASE: that do not fit
// REJECT: val cannot be reassigned
// REJECT: unresolved reference: length
// REJECT: inferred type is Int but String was expected
// REJECT: inferred type is Double but String was expected
// REJECT: using non-JVM static members protected in the superclass companion is unsupported yet: 'prot'
// REJECT: no function 'bar' takes 0 arguments
open class P { companion object { fun bar(x: Int) = "P"; val foo = 1; val ro = "P"; protected fun prot() = "P"; internal fun int() = "P" } }
class Out { fun bar(x: String) = "Out"; val foo = "Out"; var ro = "Out"; fun prot() = "Out"; fun int() = "Out"; fun run1(f: () -> Unit) = f()
    inner class In : P() {
        fun a() { bar(1.0); bar("a"); bar(1); foo.length; ro = "x"; println(prot()); println(int()) }
        fun b() { run1 { foo.length; ro = "y" }; val s: String = foo; bar() }
    } }
fun main() { }
// CASE: with an error in the initializer that a write infers the type from
// REJECT: unresolved reference: bad
class K : P() { fun s() = run { foo = "x" } }
open class P { companion object { var foo = bad() } }
fun main() { K().s(); println("ran") }
// CASE: of a private companion in a library
// REJECT: class Base.Companion is not public
// REJECT: class Base.Companion is not public
// FILE: lib/Base.kt
package lib
open class Base { private companion object { fun log() = "lib"; @JvmStatic fun st() = "lib" } }
// FILE: Main.kt
import lib.*
class A : Base() { fun a() = log() + st() }
fun main() { println(A().a()) }
// CASE: that are internal constants and fields of a library
// REJECT: cannot access 'INT': it is internal in 'Some
// REJECT: cannot access 'jf': it is internal in 'Some
// REJECT: cannot access 'INT': it is internal in 'Ob
// REJECT: cannot access 'jf': it is internal in 'Ob
// FILE: lib/Some.kt
package lib
open class Some { companion object { internal const val INT = "lib"; @JvmField internal val jf = "lib" } }
object Ob { internal const val INT = "lib"; @JvmField internal val jf = "lib" }
// FILE: Main.kt
import lib.*
fun main() { println(Some.INT + Some.jf); println(Ob.INT + Ob.jf) }
