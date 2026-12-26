// REJECT: class 'Child' is not abstract and does not implement abstract member 'name'
// A superclass's property doesn't implement one that a class below it makes abstract again.
interface Named { val name: String }

open class Base { open val name: String = "base" }

abstract class Middle : Base() { abstract override val name: String }

abstract class Lower : Middle()

class Child : Lower(), Named

fun main() {
    println(Child().name)
}
