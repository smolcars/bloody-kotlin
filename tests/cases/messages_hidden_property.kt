// MESSAGES:
// A property that is deprecated with level HIDDEN, where nothing else has its name.
open class A {
    @Deprecated("", level = DeprecationLevel.HIDDEN) var hidden: Int = 1
    fun own() = hidden
    fun assign() { hidden = 2 }
    fun change() { this.hidden += 2 }
}
class B : A() { fun go() = hidden }
fun use(a: A) = a.hidden
fun Use(a: A) = with(a) { hidden }
fun assign(a: A) { a.hidden = 3 }
interface I { val other: Int }
class C : I { @Deprecated("", level = DeprecationLevel.HIDDEN) override val other: Int = 1 }
fun other(c: C) = c.other
