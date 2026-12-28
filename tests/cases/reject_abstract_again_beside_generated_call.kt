// REJECT: class 'C' is not abstract and does not implement abstract member 'f'
// OPTIONS: -jvm-default=disable
// The superclass only calls the body of the interface above, which the interface beside it makes abstract again.
interface Bodies { fun f() = 2 }
interface Again : Bodies { abstract override fun f(): Int }
open class OfBodies : Bodies
class C : OfBodies(), Again
