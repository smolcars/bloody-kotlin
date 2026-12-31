// kotlinc calls the superclass's getter for `super.x`, but the override of a Java setter for `super.x = v`.
// CASE: custom increments
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun dec(): Counter { println("dec $n"); return Counter(n - 1) }
    operator fun plus(more: Int): Counter { println("plus $n"); return Counter(n + more) }
}

class Child : Parent() {
    override fun getX(): Counter { println("child get"); return super.getX() }
    override fun setX(value: Counter) { println("child set ${value.n}"); super.setX(value) }

    fun run() {
        super.x++
        ++super.x
        super.x--
        --super.x
        println((super.x++).n)
        println((++super.x).n)
        super.x += 5
        val later = { --super.x; super.x++ }
        println(later().n)
        Inner().run()
        println("explicit")
        super.setX(Counter(1))
        println(super.getX().n)
        println("field")
        super.field++
        println((++super.field).n)
    }

    inner class Inner {
        fun run() { ++super@Child.x; super@Child.x += 2 }
    }
}

fun main() { Child().run() }
// FILE: Parent.java
public class Parent {
    private Counter x = new Counter(5);
    public Counter field = new Counter(20);
    public Counter getX() { System.out.println("parent get"); return x; }
    public void setX(Counter value) { System.out.println("parent set " + value.getN()); x = value; }
}

// CASE: other writes
class Child : Parent() {
    override fun getText(): String { println("child get"); return super.getText() }
    override fun setText(value: String) { println("child set $value"); super.setText(value) }
    override fun getNumber(): Int { println("child get"); return super.getNumber() }
    override fun setNumber(value: Int): Parent { println("child set $value"); return super.setNumber(value) }

    fun run() {
        super.text = "b"
        super.text += "c"
        println(super.text)
        super.number = 1
        super.number += 2
        super.number++
        println(++super.number)
        println(super.number--)
        val later = { super.number = 7 }
        later()
    }
}

fun main() { Child().run() }
// FILE: Parent.java
public class Parent {
    private String text = "a";
    private int number;
    public String getText() { System.out.println("parent get"); return text; }
    public void setText(String value) { System.out.println("parent set " + value); text = value; }
    public int getNumber() { System.out.println("parent get"); return number; }
    public Parent setNumber(int value) { System.out.println("parent set " + value); number = value; return this; }
}

// CASE: Kotlin properties
import lib.Library

open class Source {
    open var x = 1
        get() { println("source get"); return field }
        set(value) { println("source set $value"); field = value }
}

class Child : Source() {
    override var x: Int
        get() { println("child get"); return super.x }
        set(value) { println("child set $value"); super.x = value }
    fun run() { super.x = 2; super.x += 3; ++super.x }
}

class LibraryChild : Library() {
    override var x: Int
        get() { println("child get"); return super.x }
        set(value) { println("child set $value"); super.x = value }
    fun run() { super.x = 2; super.x += 3; ++super.x }
}

fun main() { Child().run(); LibraryChild().run() }
// FILE: lib/Library.kt
package lib
open class Library {
    open var x = 1
        get() { println("library get"); return field }
        set(value) { println("library set $value"); field = value }
}

// CASE: protected and inherited
import other.Named

open class Middle : Named() {
    override fun getName(): String { println("middle get"); return super.getName() }
    override fun setName(value: String) { println("middle set $value"); super.setName(value) }
}

class Child : Middle() {
    override fun setName(value: String) { println("child set $value"); super.setName(value) }
    fun run() { super.name = "b"; super.name += "c" }
}

class Hidden : Parent() {
    override fun setHidden(value: Int) { println("child set $value"); super.setHidden(value) }

    fun run() {
        ++super.hidden
        val later = { super.hidden += 2 }
        later()
        object : Runnable { override fun run() { super@Hidden.hidden++ } }.run()
    }
}

class Implemented : Abstract() {
    override fun setNumber(value: Int) { println("child set $value") }
    fun run() { super.number = 2; super.number += 1 }
}

fun main() { Child().run(); Hidden().run(); Implemented().run() }
// FILE: Parent.java
public class Parent {
    private int hidden;
    protected int getHidden() { System.out.println("parent get"); return hidden; }
    protected void setHidden(int value) { System.out.println("parent set " + value); hidden = value; }
}
// FILE: Abstract.java
public abstract class Abstract {
    public int getNumber() { return 4; }
    public abstract void setNumber(int value);
}
// FILE: other/Named.java
package other;
public class Named {
    private String name = "a";
    public String getName() { System.out.println("parent get"); return name; }
    public void setName(String value) { System.out.println("parent set " + value); name = value; }
}

// CASE: interface
class Child : Named {
    override fun getName(): String { println("child get"); return "child" }
    override fun setName(value: String) { println("child set $value") }
    fun run() { super.name = "b"; super<Named>.name += "c" }
}

fun main() { Child().run() }
// FILE: Named.java
public interface Named {
    default String getName() { System.out.println("interface get"); return "interface"; }
    default void setName(String value) { System.out.println("interface set " + value); }
}
