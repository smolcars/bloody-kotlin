// REJECT: abstract member cannot be accessed directly
// A hidden property without context parameters doesn't implement one that has them.
interface Shown { context(_: Int) val x: Int }
open class HasHidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Int = 5 }
abstract class Both : Shown, HasHidden()
abstract class Reads : Both() { fun read() = with(1) { super.x } }

fun main() {}
