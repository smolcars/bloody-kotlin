// REJECT: class 'C' is not abstract and does not implement abstract member 'x'
// OPTIONS: -jvm-default=disable
// As for a function: the superclass only calls the body of the interface above.
interface Bodies { val x: Int get() = 1 }
interface Again : Bodies { abstract override val x: Int }
open class OfBodies : Bodies
class C : OfBodies(), Again
