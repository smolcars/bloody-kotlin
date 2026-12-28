// MESSAGES:
// If the property that stands for those of several supertypes is hidden, none is found.
package p

interface Shown { val x: Int }
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
interface HiddenText { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: String }
interface HidesIt : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 1 }
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int = 1 }
open class Implements : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int = 1 }
open class Middle : Implements()
open class Has(val x: Int)

class OfSuperclass : Base(), Shown
class OfFartherSuperclass : Middle(), Shown
abstract class First : Hidden, Shown
class VisibleImplements : Hidden, Has(2)
class PassesOn(h: Hidden) : Hidden by h
class HiddenFirst : HidesIt, Shown
interface Other
class OfSuper : HidesIt, Other { fun read() = super.x }

fun superclass() = OfSuperclass().x
fun farther() = OfFartherSuperclass().x
fun first(a: First) = a.x
fun implemented() = VisibleImplements().x
fun passed(a: PassesOn) = a.x
fun hiddenFirst() = HiddenFirst().x
