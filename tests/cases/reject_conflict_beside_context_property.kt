// REJECT: class 'C' is not abstract and does not implement abstract member 'x'
// The property with a context parameter has nothing to do with the other ones, which still clash.
interface I1 { val x: Int }
interface I2 : I1 { override val x: Int get() = 1 }
interface Other { val x: Int get() = 2 }
interface Extra { context(s: String) val x: Int get() = s.length }
class C : I1, I2, Other, Extra
