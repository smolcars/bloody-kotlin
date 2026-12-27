// REJECT: cannot weaken access privilege 'protected' for 'f'
// Parent's f, an override without a modifier, is as protected as Grand's, also before both are declared.
class Sub : Parent(), I
open class Parent : Grand() { override val f: Int = 2 }
open class Grand { protected open val f: Int = 1 }
interface I { val f: Int }
fun main() { println((Sub() as I).f) }
