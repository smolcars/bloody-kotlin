// REJECT: foo
// A Java class implements a val of one interface and a var of another. For kotlinc it has the val, which can't implement the var of a third.
interface A { val foo: Int? }
interface B { var foo: Int? }
interface C { var foo: Int? }

abstract class Sub : J(), C
class Whole : Sub()

fun main() {
    val whole = Whole()
    whole.foo = 2
    println(whole.foo)
}
// FILE: J.java
public class J implements A, B {
    private Integer value = 1;
    public Integer getFoo() { return value; }
    public void setFoo(Integer v) { value = v; }
}
