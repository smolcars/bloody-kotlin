// REJECT: unresolved reference
// A later bound's property outdoes a hidden one only if its type is more specific, with the bound's type arguments.
open class Base
interface Hidden { @Deprecated("", level = DeprecationLevel.HIDDEN) val x: Base }
interface Shown<B : Base> { val x: B }

fun <T> read(t: T): Base where T : Hidden, T : Shown<Base> = t.x

fun main() {}
