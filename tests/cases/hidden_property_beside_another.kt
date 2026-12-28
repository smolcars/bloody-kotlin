// Of two properties with the same name in a class, the one that isn't hidden is read, whichever comes first. A hidden
// constructor property gives way too, as does one with the annotation's target written, and a hidden override together
// with what it overrides.
// FILE: OfJava.java
public class OfJava extends Has {
    public OfJava() { super(9); }
}
// FILE: Main.kt
val a = "top"
val top = "top"

class First {
    @Deprecated("", level = DeprecationLevel.HIDDEN) val a = 1
    val a = "member"
    fun read() = a + this.a
}

class Second {
    val a = "member"
    @Deprecated("", level = DeprecationLevel.HIDDEN) val a = 1
    fun read() = a + this.a
}

class OfConstructor(@Deprecated("", level = DeprecationLevel.HIDDEN) val top: Int) {
    val initial = top
    fun read() = top
}

class ForAll {
    @all:Deprecated("", level = DeprecationLevel.HIDDEN) val top: Int = 1
    fun read() = top
}

class InContext {
    @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) val x: Int get() = 1
    context(_: Int) val x: Int get() = 2
}

class WithTarget {
    @property:Deprecated("", level = DeprecationLevel.HIDDEN) val top: Int = 1
    fun read() = top
}

open class Parent { open val top: Int = 1 }

open class Child : Parent() {
    @Deprecated("", level = DeprecationLevel.HIDDEN) override val top: Int = 2
    fun read() = top
}

class Grandchild : Child()

// Of several supertypes' properties, one stands for all: the first in the written order, or else the one of the most
// specific type or a var. That a superclass's implements an interface's doesn't matter.
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int }
interface Shown { val x: Int }
open class Has(open val x: Int)
class ShownFirst : Shown, Hidden { override val x = 1 }
class OfSuperclass : Has(2), Hidden
open class HasHidden : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int get() = 5 }
class HiddenImplements : Shown, HasHidden()
open class Middle : HasHidden()
class HiddenFarther : Shown, Middle()
open class HasText(val y: String)
class SpecificSuperclass : HiddenText, HasText("superclass")
interface Changes { var x: Int }
class IsVariable : Hidden, Changes { override var x = 6 }
abstract class Variable : Hidden, Changes
class OfVariable : Variable() { override var x = 7 }
interface HiddenText { @Deprecated("", level = DeprecationLevel.HIDDEN) val y: CharSequence }
interface ShownText { val y: String }
abstract class Specific : HiddenText, ShownText
class IsSpecific : Specific() { override val y = "specific" }
open class HasPrivate { @Deprecated("", level = DeprecationLevel.HIDDEN) private val x: Int = 3 }
abstract class NotPrivate : HasPrivate(), Shown
class IsNotPrivate : NotPrivate() { override val x = 4 }
open class ForInt { context(_: Int) val z: String get() = "for Int" }
class ForText : ForInt() {
    @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) val z: String get() = "for String"
}
val ForText.z: String get() = "extension"
open class ReadBySuper : Shown, HasHidden()
class ReadsSuper : ReadBySuper() { fun read() = super.x }
open class OfContexts {
    context(_: Int) open val x: String get() = "for Int"
    context(_: String) open val x: String get() = "for String"
}
class HidesOne : OfContexts() { @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) override val x: String get() = "hidden" }
val HidesOne.x: String get() = "extension"
open class OfThree {
    context(_: Int) open val x: String get() = "for Int"
    context(_: Long) open val x: String get() = "for Long"
    context(_: String) open val x: String get() = "for String"
}
class HidesOneOfThree : OfThree() { @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) override val x: String get() = "hidden" }
val HidesOneOfThree.x: String get() = "extension"
interface HiddenAny { @Deprecated("", level = DeprecationLevel.HIDDEN) val value: Any }
abstract class LibraryIsSpecific : HiddenAny, Lazy<Int>
class IsLibrarySpecific : LibraryIsSpecific() {
    override val value = 11
    override fun isInitialized() = true
}
fun <T> assign(t: T) where T : Hidden, T : Changes { t.x = 12 }
class ThroughJava : OfJava(), Hidden
abstract class LibraryFirst : Lazy<Int>, HiddenValue
interface HiddenValue { @Deprecated("", level = DeprecationLevel.HIDDEN) val value: Int }
class IsLibrary : LibraryFirst() {
    override val value = 10
    override fun isInitialized() = true
}
fun <T> ofBounds(t: T): Int where T : Shown, T : Hidden = t.x
fun <T> ofVariable(t: T): Int where T : Hidden, T : Changes = t.x
fun <T> ofSpecific(t: T): String where T : HiddenText, T : ShownText = t.y
interface HiddenLater { val y: String }
class ImplementsHidden : HiddenLater { @Deprecated("", level = DeprecationLevel.HIDDEN) override val y = "passed on" }
class PassesOn(h: ImplementsHidden) : HiddenLater by h
interface HidesIt : Shown { @Deprecated("", level = DeprecationLevel.HIDDEN) override val x: Int }
abstract class ShownBeforeHidden : Shown, HidesIt
class IsShown : ShownBeforeHidden() { override val x = 8 }
open class Inferred { open val top get() = Overrides().top }
class Overrides : Inferred() { @Deprecated("", level = DeprecationLevel.HIDDEN) override val top: String = "hidden" }
val Overrides.top: String get() = "extension"

fun main() {
    println(First().read() + First().a)
    println(Second().read() + Second().a)
    println(OfConstructor(5).read() + OfConstructor(5).initial)
    println(with(OfConstructor(5)) { top })
    println(WithTarget().read() + with(WithTarget()) { top })
    println(ForAll().read() + with(ForAll()) { top })
    println(with(1) { InContext().x })
    println(Child().read() + with(Child()) { top } + with(Grandchild()) { top })
    println((Child() as Parent).top)
    println(with(Parent()) { top })
    println("${ShownFirst().x} ${OfSuperclass().x} ${(IsNotPrivate() as NotPrivate).x}")
    println((IsSpecific() as Specific).y + with(1) { ForText().z } + PassesOn(ImplementsHidden()).y)
    println("${(IsShown() as ShownBeforeHidden).x} ${Inferred().top}")
    println("${HiddenImplements().x} ${with(HiddenFarther()) { x }} ${SpecificSuperclass().y}")
    println("${IsVariable().x} ${(OfVariable() as Variable).x}")
    println("${ThroughJava().x} ${(IsLibrary() as LibraryFirst).value} ${ofBounds(ShownFirst())}")
    println("${ReadsSuper().read()} ${with("") { HidesOne().x }} ${with(1) { HidesOne().x }}")
    println(with("") { with(1L) { HidesOneOfThree().x } } + with(1) { with("") { HidesOneOfThree().x } })
    println("${(IsLibrarySpecific() as LibraryIsSpecific).value + 1} ${IsVariable().also { assign(it) }.x}")
    println("${ofVariable(IsVariable())} ${ofSpecific(IsSpecific())}")
}
