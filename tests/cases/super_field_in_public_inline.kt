// kotlinc lets public inline functions read `super.field`, so their copies in other classes and modules have to call the superclass too.
import lib.*

class Mine : Base() {
    override var field = "mine"
    override fun field(more: Int) = "mine $more"
    inline fun read(run: () -> Unit): String { run(); return super.field }
    inline fun call(run: () -> Unit): String { run(); return super.field(1) }
    fun own() = "${read {}} ${call {}}"
}

class MineOfJava : JavaField() {
    inline fun change(value: Int, run: () -> Unit): Int { super.field = value; ++super.field; run(); return super.field }
}

interface Marker

class MineOfGetter : JavaGetter() {
    override fun getField() = "mine"
    inline fun read(run: () -> Unit): String { run(); return super.field }
}

class MineOfDefault : JavaDefault {
    override fun getField() = "mine"
    inline fun read(run: () -> Unit): String { run(); return super.field }
}

class Several : JavaGetter(), JavaDefault, Marker {
    override fun getField() = "several"
    inline fun read(run: () -> Unit): String { run(); return super<JavaGetter>.field + super<JavaDefault>.field }
}

class SeveralOfField : JavaField(), Marker {
    inline fun read(run: () -> Unit): Int { run(); return super.field }
}

object Elsewhere {
    fun run() = Mine().read { println("read") } + " " + Mine().call { println("call") } + " " + listOf(1).map { Mine().read {} }
}

fun main() {
    println(Mine().own())
    println(Elsewhere.run())
    println(MineOfJava().change(3) { println("changed") })
    println(MineOfGetter().read {} + MineOfDefault().read {} + Several().read {} + SeveralOfField().read {})
    println(Child().read { println("read") })
    println(Child().call { println("call") })
    println(Child().own())
}

// FILE: lib/Base.kt
package lib

open class Base {
    open var field = "base"
    open fun field(more: Int) = "base $more"
}

class Child : Base() {
    override var field = "child"
    override fun field(more: Int) = "child $more"
    inline fun read(run: () -> Unit): String { run(); return super.field }
    inline fun call(run: () -> Unit): String { run(); return super.field(2) }
    fun own() = "${read {}} ${call {}}"
}

// FILE: JavaField.java
public class JavaField {
    public int field = 1;
}

// FILE: JavaGetter.java
public class JavaGetter {
    public String getField() { return "getter"; }
}

// FILE: JavaDefault.java
public interface JavaDefault {
    default String getField() { return "default"; }
}
