// CASE: abstract
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun dec() = Counter()
    operator fun plus(more: Int) = Counter()
}

abstract class Base { abstract var x: Counter }

class Child : Base() {
    override var x = Counter()
    fun run() {
        --super.x
        super.x++
        super.x += 1
        println(++super.x)
        println(super.x--)
    }
}

// CASE: other errors
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun plus(more: Int) = Counter()
}
class Wrong {
    operator fun inc() = "text"
    operator fun plus(more: Int) = "text"
}

abstract class Base {
    abstract var x: Counter
    open var wrong = Wrong()
}

class Child : Base() {
    override var x = Counter()
    fun run() {
        ++super.wrong
        super.wrong++
        super.wrong += 1
        super.x += "text"
        super.x += missing
        super.x += kotlin.run { ++super.x; 1 }
        val text: String = ++super.x
    }
}

// CASE: setters
// REJECT: cannot assign to 'hidden': the setter is
// REJECT: val cannot be reassigned
class Counter {
    operator fun inc() = Counter()
}

open class Base {
    var hidden = Counter()
        private set
    val fixed = Counter()
}

class Child : Base() {
    fun run() {
        ++super.hidden
        super.hidden++
        ++super.fixed
        super.fixed++
    }
}

// CASE: operators
// REJECT: type mismatch: inferred type is
// REJECT: assignment operators ambiguity
class Counter {
    operator fun plus(more: Counter) = "text"
}
class Either {
    operator fun plus(more: Int) = Either()
    operator fun plusAssign(more: Int) {}
}

open class Base {
    open var x = Counter()
    open var either = Either()
}

class Child : Base() {
    fun run() {
        super.x += "text"
        super.x += Counter()
        super.either += 1
    }
}

// CASE: abstract getters of Java and libraries
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun plus(more: Int) = Counter()
}

class Child : Counted() {
    override fun getX() = Counter()
    override fun getSize() = 1
    override fun setSet(value: Int) {}
    fun run() {
        ++super.x
        super.x++
        super.x += 1
        super.x = Counter()
        println(++super.x)
        println(super.x)
        println(super.size)
        ++super.set
        super.set = 1
    }
}

class Implementing : Sized {
    override fun getSize() = 1
    fun run() = super.size
}

class Numbers : AbstractList<Int>() {
    override val size get() = super.size
    override fun get(index: Int) = index
}

class Listed : java.util.ArrayList<Int>() {
    override val size get() = super.size
}

abstract class Bare : java.util.AbstractMap<Int, Int>() {
    fun run() = super.size + super.keys.size + super.entries.size
}

class Redeclared : Again {
    override fun getX() = Counter()
    fun run() {
        ++super.x
        super.getX()
    }
}

class Inherited : AgainBase() {
    fun run() = ++super.x
}

class Text : Written() {
    fun run() = super.length
}
// FILE: Counted.java
public abstract class Counted {
    public abstract Counter getX();
    public void setX(Counter value) {}
    public abstract int getSize();
    public int getSet() { return 1; }
    public abstract void setSet(int value);
}
// FILE: Written.java
public class Written implements CharSequence {
    public int length() { return 1; }
    public char charAt(int index) { return 'a'; }
    public CharSequence subSequence(int start, int end) { return this; }
}
// FILE: Default.java
public interface Default {
    default Counter getX() { return new Counter(); }
    default void setX(Counter value) {}
}
// FILE: Again.java
public interface Again extends Default {
    Counter getX();
}
// FILE: AgainBase.java
public class AgainBase implements Again {
    public Counter getX() { return new Counter(); }
}
// FILE: Sized.java
public interface Sized {
    int getSize();
}

// CASE: public inline functions
// NAMES:
class Counter {
    operator fun inc() = Counter()
    operator fun plus(more: Int) = Counter()
}

class Changing {
    operator fun plusAssign(more: Int) {}
}

open class Base : Fields() {
    open var x = Counter()
    open var number = 1
    open val all = arrayListOf(Counter())
    open var changing = Changing()
    open val fixed = Changing()
    @JvmField var exposed = 1
}

class Child : Base() {
    inline fun prefix(run: () -> Unit) { ++super.x; run() }
    inline fun postfix(run: () -> Unit) { super.x++; run() }
    inline fun plus(run: () -> Unit) { super.x += 1; run() }
    inline fun used(run: () -> Unit) { println(++super.x); println(super.x++); run() }
    inline fun set(run: () -> Unit) { super.x = super.x; run() }
    inline fun read(run: () -> Unit) { println(super.x); run() }
    inline fun numbers(run: () -> Unit) { ++super.number; super.number += 1; println(super.number++); run() }
    inline fun elements(run: () -> Unit) { ++super.all[0]; super.all[0] += 1; super.all[0] = Counter(); run() }
    inline fun changes(run: () -> Unit) { super.fixed += 1; run() }
    inline fun javaFields(run: () -> Unit) { super.number1 = 1; ++super.number1; super.number1 += 1; super.counter++; super.counter += 1; run() }
    inline fun jvmField(run: () -> Unit) { super.exposed = 1; ++super.exposed; run() }
}
// FILE: Fields.java
public class Fields {
    public int number1;
    public Counter counter;
}
