// REJECT: class 'C' is not abstract and does not implement abstract member 'x'
// Neither the body of an interface nor the one further up implements what a superclass makes abstract again.
interface I1 { val x: Int }
interface I2 : I1 { override val x: Int get() = 1 }
open class Grand { open val x: Int = 10 }
abstract class Mid : Grand() { abstract override val x: Int }
abstract class Base : Mid()
class C : Base(), I1, I2
