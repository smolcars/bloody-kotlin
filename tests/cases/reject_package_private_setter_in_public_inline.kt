// REJECT: non-public-API function 'setCount'
// Reading the property is allowed here; counting it up calls the setter.
inline fun raise(counter: Counter) { println(counter.count); counter.count++ }
fun main() { raise(Counter()) }

// FILE: Counter.java
public class Counter {
    public int getCount() { return 1; }
    void setCount(int value) {}
}
