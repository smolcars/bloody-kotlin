// A Java `Integer` property is an `Int!`. `super.x` keeps it boxed, as `this.x` does, so it can be null and be kept in a local.
// CASE: reported
class Child : Parent() {
    fun prefix() { val v = ++super.x; println(v) }
    fun postfix() { val v = super.x++; println(v) }
}

fun main() { Child().prefix(); Child().postfix() }
// FILE: Parent.java
public class Parent {
    public Integer getX() { return 5; }
    public void setX(Integer x) {}
}

// CASE: order of accessors
class Child : Parent() {
    override fun getX(): Int? { println("child get"); return super.getX() }
    override fun setX(value: Int?) { println("child set $value"); super.setX(value) }

    fun ofSuper() {
        val a = ++super.x
        println(a)
        val b = super.x++
        println(b)
        val c = --super.x
        println(c)
        val d = super.x--
        println(d)
        val typed: Int = ++super.x
        val nullable: Int? = super.x++
        val any: Any? = ++super.x
        println("$typed $nullable $any ${any is Int}")
        println(++super.x)
        println(super.x++ + 1)
        ++super.x
        super.x--
        super.x += 5
        super.x = 1
        val later = { val v = ++super.x; v }
        println(later())
        Inner().run()
    }

    inner class Inner {
        fun run() { val v = super@Child.x++; println(v); super@Child.x = null }
    }
}

fun main() { Child().ofSuper() }
// FILE: Parent.java
public class Parent {
    private Integer x = 5;
    public Integer getX() { System.out.println("parent get " + x); return x; }
    public void setX(Integer value) { System.out.println("parent set " + value); x = value; }
}

// CASE: other receivers and unboxed properties
class Child : Parent() {
    fun ofThis() {
        val a = ++this.boxed
        val b = this.boxed++
        val c = ++boxed
        println("$a $b $c")
        this.boxed = null
        println("${this.boxed}")
        this.boxed = 1
    }

    fun unboxed() {
        val a = ++super.plain
        val b = super.plain++
        val c = ++this.plain
        println("$a $b $c")
        super.plain = 7
        super.plain += 2
        println(super.plain)
    }
}

fun main() { Child().ofThis(); Child().unboxed() }
// FILE: Parent.java
public class Parent {
    private Integer boxed = 5;
    private int plain = 5;
    public Integer getBoxed() { System.out.println("get " + boxed); return boxed; }
    public void setBoxed(Integer value) { System.out.println("set " + value); boxed = value; }
    public int getPlain() { System.out.println("get " + plain); return plain; }
    public void setPlain(int value) { System.out.println("set " + value); plain = value; }
}

// CASE: null
class Child : Parent() {
    fun assign(value: Int?) {
        super.x = null
        println("${super.x}")
        super.x = value
        println("${super.x}")
        super.note = null
        println("${super.note}")
    }

    fun fail(name: String, use: () -> Unit) {
        try { use(); println("$name passed") } catch (e: NullPointerException) { println("$name failed") }
    }

    fun use() {
        super.x = null
        fail("prefix") { val v = ++super.x; println(v) }
        fail("postfix") { val v = super.x++; println(v) }
        fail("unused") { super.x++ }
        fail("plus") { super.x += 1 }
        println("${super.x}")
    }
}

fun main() { Child().assign(null); Child().assign(300); Child().use() }
// FILE: Parent.java
public class Parent {
    private Integer x = 5;
    private String note = "a";
    public Integer getX() { System.out.println("get"); return x; }
    public void setX(Integer value) { System.out.println("set " + value); x = value; }
    public String getNote() { return note; }
    public void setNote(String value) { note = value; }
}

// CASE: other types
class Child : Parent<Short>(3) {
    fun run() {
        val long = ++super.long; val oldLong = super.long++
        println("$long $oldLong")
        val double = ++super.double; val oldDouble = super.double++
        println("$double $oldDouble")
        val char = ++super.char; val oldChar = super.char++
        println("$char $oldChar")
        val byte = ++super.byte; val oldByte = super.byte++
        println("$byte $oldByte")
        val value = ++super.value; val oldValue = super.value++
        println("$value $oldValue")
        super.long += 2
        super.double /= 2
        super.char += 1
        println("${super.long} ${super.double} ${super.char}")
        super.long = null
        super.double = null
        super.char = null
        super.flag = null
        super.value = null
        println("${super.long} ${super.double} ${super.char} ${super.flag} ${super.value}")
        super.flag = true
        println("${super.flag}")
    }
}

fun main() { Child().run() }
// FILE: Parent.java
public class Parent<T> {
    private Long l = 5L;
    private Double d = 1.5;
    private Character c = 'a';
    private Byte b = 127;
    private Boolean flag = false;
    private T value;
    public Parent(T value) { this.value = value; }
    public Long getLong() { return l; }
    public void setLong(Long value) { l = value; }
    public Double getDouble() { return d; }
    public void setDouble(Double value) { d = value; }
    public Character getChar() { return c; }
    public void setChar(Character value) { c = value; }
    public Byte getByte() { return b; }
    public void setByte(Byte value) { b = value; }
    public Boolean getFlag() { return flag; }
    public void setFlag(Boolean value) { flag = value; }
    public T getValue() { return value; }
    public void setValue(T value) { this.value = value; }
}

// CASE: default methods and other accessors
class Child : Parent(), Named {
    fun run() {
        val a = ++super<Named>.count; val b = super<Named>.count++
        println("$a $b")
        super<Named>.count = null
        val c = ++super<Parent>.boxedSetter; val d = super<Parent>.boxedSetter++
        println("$c $d")
        val e = ++super<Parent>.checked; val f = super<Parent>.checked++
        println("$e $f")
        super<Parent>.text = null
        super<Parent>.text += "b"
        println(super<Parent>.text)
    }
}

fun main() { Child().run() }
// FILE: Named.java
public interface Named {
    default Integer getCount() { System.out.println("get"); return 5; }
    default void setCount(Integer value) { System.out.println("set " + value); }
}
// FILE: Parent.java
import org.jetbrains.annotations.NotNull;
public class Parent {
    private int number = 5;
    private String text = "a";
    public int getBoxedSetter() { return number; }
    public void setBoxedSetter(Integer value) { System.out.println("set " + value); number = value; }
    public @NotNull Integer getChecked() { return number; }
    public void setChecked(@NotNull Integer value) { System.out.println("set " + value); number = value; }
    public String getText() { return text; }
    public void setText(String value) { System.out.println("set " + value); text = value; }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}

// CASE: Kotlin properties of a platform type
import lib.Library
import lib.Static

open class Source {
    open var x = Java.boxed()
        get() { println("source get"); return field }
        set(value) { println("source set $value"); field = value }
}

class Child : Source() {
    fun run() {
        val a = ++super.x; val b = super.x++
        println("$a $b")
        super.x = null
        println("${super.x}")
    }
}

class LibraryChild : Library() {
    fun run() {
        val a = ++super.x; val b = super.x++
        println("$a $b")
    }
}

fun main() {
    Child().run()
    LibraryChild().run()
    val a = ++Static.x; val b = Static.x++
    println("$a $b")
}
// FILE: Java.java
public class Java { public static Integer boxed() { return 5; } }
// FILE: lib/Library.kt
package lib
open class Library {
    open var x = java.lang.Integer.getInteger("missing", 5)
        get() { println("library get"); return field }
        set(value) { println("library set $value"); field = value }
}
object Static {
    @JvmStatic var x = java.lang.Integer.getInteger("missing", 5)
}
