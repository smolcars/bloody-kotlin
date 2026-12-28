// MESSAGES:
// If the property that stands for those of several supertypes is hidden, none is found.
package p

interface Shown { val x: Int }
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
interface ShownAgain : Hidden { override val x: Int }
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int = 1 }
open class Implements : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int = 1 }
open class Middle : Implements()

class OfSuperclass : Base(), Shown
class OfFartherSuperclass : Middle(), Shown
abstract class First : Hidden, Shown
abstract class FirstOfTwo : Hidden, ShownAgain
class PassesOn(h: Hidden) : Hidden by h

fun superclass() = OfSuperclass().x
fun farther() = OfFartherSuperclass().x
fun first(a: First) = a.x
fun two(a: FirstOfTwo) = a.x
fun passed(a: PassesOn) = a.x
