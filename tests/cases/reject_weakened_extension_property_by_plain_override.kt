// REJECT: cannot weaken access privilege 'protected' for
// Parent's f, an override without a modifier, is as protected as Grand's, also before both are declared.
class Sub : Parent(), I
open class Parent : Grand() { override val Int.f: Int get() = 2 }
open class Grand { protected open val Int.f: Int get() = 1 }
interface I { val Int.f: Int }
fun main() { with(Sub() as I) { println(1.f) } }
