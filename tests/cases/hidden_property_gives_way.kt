// A property that is deprecated with level HIDDEN is no candidate: an extension, a property of an outer class or
// object, or a top-level one is, for each kind of receiver.
val top = "top"
var changed = "changed"
val A.ext: String get() = "extension"

open class A {
    @Deprecated("", level = DeprecationLevel.HIDDEN) protected var top: Int = 1
    @Deprecated("", level = DeprecationLevel.HIDDEN) var changed: Int = 2
    @Deprecated("", level = DeprecationLevel.HIDDEN) val ext: Int = 3
    @Deprecated("", level = DeprecationLevel.HIDDEN) val outer: Int = 4
    @get:Deprecated("", level = DeprecationLevel.HIDDEN) val shown: Int = 5
    fun own() = "$top ${ext.length} ${this.ext.length}"
}

class B : A() {
    fun simple(): String { changed += "!"; return top + changed + ext + this.ext }
    fun lambdas() = listOf(1).map { top.length + ext.length }
    inner class In { fun go() = top + ext + this@B.ext }
    companion object { fun make() = B().run { top + ext } }
}

class Outer {
    val outer = "outer"
    inner class C : A() { fun go() = outer.length + top.length }
    fun go(a: A) = with(a) { outer + top + ext }
}

open class Base { open val same: String get() = "base" }
class Sub : Base() { override val same: String get() = "sub" }

fun main() {
    println(A().own())
    println(B().simple() + changed)
    println(B().lambdas())
    println(B().In().go() + B.make())
    println(Outer().C().go())
    println(Outer().go(A()))
    val a: A = B()
    println(a.ext.uppercase() + a.apply { println(ext.length) }.ext)
    println(a::ext.get() + (A::ext)(a))
    println(Sub().same)
}
