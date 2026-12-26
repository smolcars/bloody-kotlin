// A Java class's property can be assigned through the setter of its Kotlin subclass.
// FILE: Base.java
public class Base {
    protected int off = 20;
    public int getOff() { return off; }
    public String getText() { return "base"; }
}
// FILE: Sub.java
public class Sub extends Internal implements Labeled {
    @Override public void setText(String s) { System.out.println("sub " + s); }
}
// FILE: Main.kt
interface Labeled { fun setText(s: String) }

open class Scroll : Base() {
    fun setOff(v: Int) { println("set $v"); off = v }
    fun setText(s: String): Int { println("text $s"); return 1 }
}

class Shifted : Scroll() {
    override fun getOff() = super.getOff() + 1
    fun go() { off = 3 }
}

abstract class Internal : Base() {
    internal fun setOff(v: Int) { println("internal $v") }
}

class Inlined : Base(), Labeled {
    override fun setText(s: String) { println("label $s") }
    inline fun setOff(v: Int) { println("inline $v") }
}

fun main() {
    val s = Scroll()
    s.off -= 15
    s.text = "a"
    s.off++
    println(s.off)
    val t = Shifted()
    t.off = 7
    t.go()
    println(t.off)
    with(s) { off = 1 }
    Sub().text = "x"
    Sub().off = 4
    val i: Inlined? = Inlined()
    i?.off = 6
    i?.text += "z"
}
