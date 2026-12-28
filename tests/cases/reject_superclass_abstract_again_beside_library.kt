// REJECT: class 'C' is not abstract and does not implement abstract member
// The property of a library's interface has no implementation either if the nearest superclass makes it abstract.
// FILE: lib/Lib.kt
package lib

interface OfLibrary { val x: Int }
// FILE: Main.kt
import lib.*

open class Grand { open val x: Int = 10 }
abstract class Mid : Grand() { abstract override val x: Int }
class C : Mid(), OfLibrary
