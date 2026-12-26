// REJECT: class 'Child' is not abstract and does not implement abstract member 'name'
// A field that a Java superclass has doesn't implement an interface's property.
// FILE: Base.java
public class Base {
    public String name = "base";
}
// FILE: Main.kt
interface Named { val name: String }

class Child : Base(), Named

fun main() {
    println((Child() as Named).name)
}
