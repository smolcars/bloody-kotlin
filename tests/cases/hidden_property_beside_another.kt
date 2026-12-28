// Of two properties with the same name in a class, the one that isn't hidden is read, whichever comes first. A hidden
// constructor property gives way too, as does one with the annotation's target written, and a hidden override together
// with what it overrides.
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
}
