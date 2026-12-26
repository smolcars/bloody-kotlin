// REJECT: class 'Child' is not abstract and does not implement abstract member 'name'
// Only a property with the same context parameters implements an interface's.
interface Named { val name: String }

open class Base { context(s: String) val name: String get() = s }

class Child : Base(), Named

fun main() {
    println((Child() as Named).name)
}
