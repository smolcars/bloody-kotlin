// REJECT: class 'OfAnother' is not abstract and does not implement abstract member 'x'
// A body in an interface doesn't implement the property of an interface that it doesn't extend.
// FILE: lib/Lib.kt
package lib

interface OfLibrary { val x: Int }
// FILE: Main.kt
import lib.*

interface I1 { val x: Int }
interface I2 : I1 { override val x: Int get() = 1 }
class OfAnother : OfLibrary, I1, I2
