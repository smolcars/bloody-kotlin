// A hidden property beside a visible one: bounds are compared with their type arguments, an extension of a later bound is
// found, super runs a hidden implementation of any kind, and context parameters tell properties of the class path apart.
interface HiddenOf<A> { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: A }
interface ShownText { val x: String }
fun <T> readText(t: T): String where T : HiddenOf<CharSequence>, T : ShownText = t.x

interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val y: Int }
interface Shown { val y: Int }
val Shown.y: String get() = "extension"
fun <T> readExtension(t: T): String where T : Hidden, T : Shown = t.y

interface Number { val n: Int }
open class HasField : Number { @Deprecated("", level = DeprecationLevel.HIDDEN) override val n: Int = 5 }
open class OfField : Number, HasField()
class ReadsField : OfField() { fun read(): Int = super.n }

@JvmInline value class Wrapped(val n: Int)
interface HasWrapped { val w: Wrapped }
open class HidesWrapped : HasWrapped { @Deprecated("", level = DeprecationLevel.HIDDEN) override val w: Wrapped = Wrapped(6) }
open class OfWrapped : HasWrapped, HidesWrapped()
class ReadsWrapped : OfWrapped() { fun read(): Wrapped = super.w }

open class Generic<T> : Number { @Deprecated("", level = DeprecationLevel.HIDDEN) override val n: Int get() = 7 }
open class OfGeneric : Number, Generic<String>()
class ReadsGeneric : OfGeneric() { fun read(): Int = super.n }

interface InContext { @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) val value: Int get() = 1 }
abstract class BeforeLazy : InContext, Lazy<Int>
fun read(c: BeforeLazy): Int = c.value
open class IsLazy : Lazy<Int> {
    override val value: Int get() = 2
    override fun isInitialized() = true
}
class BesideLazy : IsLazy() { @Deprecated("", level = DeprecationLevel.HIDDEN) context(_: String) val value: Int get() = 1 }
class IsBeforeLazy : BeforeLazy() {
    override val value: Int get() = 3
    override fun isInitialized() = true
}

fun main() {
    println(readText(object : HiddenOf<CharSequence>, ShownText { override val x = "text" }))
    println(readExtension(object : Hidden, Shown { override val y = 1 }))
    println("${ReadsField().read()} ${ReadsWrapped().read().n} ${ReadsGeneric().read()}")
    println("${BesideLazy().value} ${read(IsBeforeLazy())}")
}
