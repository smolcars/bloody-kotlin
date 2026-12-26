// FILE: lib/Base.kt
package lib

open class Base(private val id: Int) {
    protected open val name = "base$id"
    protected fun call() = "call$id"
    protected val String.tagged get() = "$this$id"
    protected operator fun plus(other: Int) = "plus$other"
    protected operator fun get(i: Int) = "get$i"
    protected operator fun set(i: Int, value: String) { println("set $i $value") }
    protected operator fun iterator() = listOf("a", "b").iterator()
    protected operator fun component1() = "first$id"
    protected operator fun contains(value: String) = value == name
    var limited = "limited"
        protected set
}
// FILE: view/View.java
package view;
public class View {
    protected String getSecret() { return "secret"; }
}
// FILE: Main.kt
import lib.Base

// What a public inline function may still do with protected members.
class Derived : Base(1) {
    // The copies of these are in this module or in subclasses.
    internal inline fun internalOne() = name + call() + "x".tagged + this[0] + (this + 1)
    private inline fun privateOne() = name + call()
    protected inline fun protectedOne(): String {
        limited = "changed"
        return limited
    }
    fun all() = internalOne() + privateOne() + protectedOne()

    // An object's own members, whose class is copied too.
    inline fun own(): String = object : Base(2) {
        fun show(): String {
            this[5] = "five"
            for (x in this) println(x)
            val (first) = this
            return name + call() + "y".tagged + (this + 3) + this[4] + first + ("base2" in this)
        }
    }.show()

    // The getter is public.
    inline fun read() = limited

    // Public again, unlike the one it overrides.
    public override val name get() = "derived"
    inline fun again() = name
}

class Panel : view.View() {
    inline fun own(): String = object : view.View() { fun show() = secret + getSecret() }.show()
    internal inline fun internalOne() = secret
}

fun main() {
    val derived = Derived()
    println(derived.all())
    println(derived.own())
    println(derived.read())
    println(derived.again())
    println(Panel().own())
    println(Panel().internalOne())
}
