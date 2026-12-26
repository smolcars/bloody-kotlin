// The public fields and accessors of Java classes in public inline
// functions, which are public API as those of Kotlin classes are.
package app

import counters.Counter

inline fun total(counter: Counter): Int = counter.count + counter.names.size + Counter.made

inline fun raise(counter: Counter) {
    counter.count += 2
    counter.step++
    with(counter) {
        count++
        step = step * 10
    }
    Counter.made = 5
}

class Sub : Counter() {
    inline fun own(): String = "$count $step ${this.count} ${names.size}"
    inline fun grow() {
        count = 40
        step = 4
    }
    protected inline fun near() = count + hidden
    private inline fun nearer() = hidden + level
    fun all() = near() + nearer()
}

inline fun stepOf(counter: Counter): Int = counter.level

fun main() {
    val counter = Counter()
    println(total(counter))
    raise(counter)
    println("${counter.count} ${counter.step} ${total(counter)}")
    val sub = Sub()
    println(sub.own())
    sub.grow()
    println("${sub.own()} ${sub.all()} ${stepOf(sub)}")
}

// FILE: counters/Counter.java
package counters;

import java.util.ArrayDeque;

public class Counter {
    public static int made;
    public int count = 1;
    public final ArrayDeque<String> names = new ArrayDeque<>();
    protected int hidden = 7;
    private int step = 1;
    private int level = 3;

    public Counter() {
        names.add("a");
        made++;
    }

    public int getStep() {
        return step;
    }

    public void setStep(int value) {
        step = value;
    }

    public int getLevel() {
        return level;
    }

    void setLevel(int value) {
        level = value;
    }
}
