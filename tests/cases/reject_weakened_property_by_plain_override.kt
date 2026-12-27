// REJECT: cannot weaken access privilege 'protected' for 'f'
// Parent's f, an override without a modifier, is as protected as Grand's.
open class Grand { protected open val f: Int = 1 }
open class Parent : Grand() { override val f: Int = 2 }
interface I { val f: Int }
class Sub : Parent(), I
fun main() { println((Sub() as I).f) }
