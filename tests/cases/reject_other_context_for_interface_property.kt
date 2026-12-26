// REJECT: class 'Child' is not abstract and does not implement abstract member 'name'
// Neither does a superclass's private one, nor one with another context.
interface Named { context(s: String) val name: String }

open class Base { context(s: Int) val name: String get() = "$s"; context(s: String) private val name: String get() = s }

class Child : Base(), Named

fun main() {
    println(Child())
}
