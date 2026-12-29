// CASE: a member of an object
import kotlin.reflect.KClass
import m.Sources.register
import m.Sources.drop
class Test {
    fun test() = register(String::class)
    fun drop(name: String): String = drop(name.length.toLong())
    companion object {
        private var count = 0L
        private fun register(k: KClass<*>): String = synchronized(k) { val s = register(count to k); count++; s }
        fun again() = register(5L to "x")
    }
    fun more() = register(7L to 1)
}
fun main() { println(Test().test()); println(Test.again()); println(Test().more()); println(Test().drop("abc")) }
// FILE: lib/Lib.kt
package m
object Sources { fun register(p: Pair<Long, Any>) = "source ${p.first}"; fun drop(id: Long) = "drop $id" }
// CASE: beside a function of the companion
import lib.Source
import lib.Sources.other
import lib.Sources.register
import kotlin.reflect.KClass
class A : Source
class Test {
    fun f() = register(A::class)
    fun g() = other("x") + other(1)
    companion object {
        private var count = 0L
        private fun register(k: KClass<*>): Source = synchronized(k) { val s = A(); register(count to s); count++; s }
        private fun other(s: String) = "companion $s"
    }
}
fun main() { println(Test().f() is A); println(Test().g()) }
// FILE: lib/Lib.kt
package lib
interface Source
object Sources { fun register(s: Pair<Long, Source>) { println("sources ${s.first}") }; fun other(n: Int) = "object $n"; fun String.shown() = "object <$this>" }
// CASE: a function around the class
class Key<T : Any> : Comparator<T> {
    override fun compare(first: T, second: T): Int = compare(first.toString(), second.toString())
    companion object {
        @JvmStatic fun compare(first: CharSequence, second: CharSequence): Int = compare(first.toString(), second.toString()) + 100
        @JvmStatic fun compare(first: String, second: String): Int = first.length - second.length
    }
}
class Own<T> {
    fun put(x: T): String = put(x.toString())
    companion object { fun put(x: String) = "own $x" }
}
class Outer {
    fun log(x: String) = "outer $x"
    inner class In<T : Any> { fun log(x: T): String = log("$x!") }
}
fun top(x: String) = "top $x"
class Top<T> { fun top(x: T): String = top("$x?") }
fun main() { println(Key<Int>().compare(1, 200)); println(Own<Int>().put(3)); println(Outer().In<Int>().log(4)); println(Top<Int>().top(5)) }
// CASE: a class with the name of the function
class Reader(val n: List<Int>)
class T {
    private fun Reader(s: String) = Reader(s.map { it - '0' })
    fun f() = Reader("12").n
}
class U { private fun Reader(s: String): Reader { val all = s.map { it - '0' }; return Reader(all) }; fun f() = Reader("34").n }
fun main() { println(T().f()); println(U().f()) }
// CASE: classes and companions around the code before an import
// FILE: m/Obj.kt
package m
object Obj {
    fun Reader(n: List<Int>) = "import"
    fun f(n: Long) = "import"
}
// FILE: Main.kt
import m.Obj.Reader
import m.Obj.f
fun n() = 1L
class Around {
    class Reader(val n: List<Int>) { override fun toString() = "nested" }
    fun direct(): Any = Reader(listOf(1))
    class Member { fun Reader(s: String) = "member"; fun t(): Any = Reader(listOf(1)) }
    class Companied {
        companion object { fun Reader(s: String) = "companion" }
        fun t(): Any = Reader(list())
    }
    companion object { fun list() = listOf(1) }
}
class Own {
    class Reader(val n: List<Int>) { override fun toString() = "nested" }
    fun Reader(s: String) = Reader(listOf(1))
    fun t(): Any = Reader("")
}
open class Above { class Reader(val n: List<Int>) { override fun toString() = "above" } }
class Below : Above() { fun Reader(s: String) = "member"; fun t(): Any = Reader(listOf(1)) }
class A {
    companion object { fun f(n: Long) = "A" }
    class B {
        fun f(s: String) = "member"
        companion object { fun f(s: Int) = "B" }
        fun t() = f(n())
    }
    class C {
        companion object { fun f(s: String) = "C" }
        fun t() = f(n())
    }
    class D {
        companion object { fun f(s: String) = "D" }
        class E {
            companion object { fun f(n: Long, s: String = "") = "E" }
            fun t() = f(n())
        }
    }
}
class Z { companion object { fun f(s: String) = "Z" }; fun t() = f(n()) }
fun main() {
    println("${Around().direct()} ${Around.Member().t()} ${Around.Companied().t()} ${Own().t()} ${Below().t()}")
    println("${A.B().t()} ${A.C().t()} ${A.D.E().t()} ${Z().t()}")
}
// CASE: an import before a class of the package
// FILE: m/Obj.kt
package m
object Obj { fun Reader(n: List<Int>) = "import" }
// FILE: Main.kt
import m.Obj.Reader
class Reader(val n: List<Int>) { override fun toString() = "package" }
class A {
    fun Reader(s: String): Any = Reader(listOf(1))
    fun t(): Any = Reader("")
}
fun main() = println(A().t())
