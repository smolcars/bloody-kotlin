// REJECT: cannot weaken access privilege 'protected' for 'ext'
// Parent's ext, an override without a modifier, is as protected as Grand's.
open class Grand { protected open fun Int.ext(): Int = this + 1 }
open class Parent : Grand() { override fun Int.ext(): Int = this + 10 }
interface I { fun Int.ext(): Int }
class Sub : Parent(), I
fun main() { with(Sub() as I) { println(1.ext()) } }
