// REJECT: class 'AbstractAgain' is not abstract and does not implement abstract member 'x'
// The last of three interfaces makes the property abstract again, and the others' default doesn't count.
interface I1 { val x: Int }
interface I2 : I1 { override val x: Int get() = 1 }
interface I3 : I2 { override val x: Int }
class AbstractAgain : I1, I2, I3

fun main() {}
