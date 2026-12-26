// REJECT: non-public-API function 'getCount'
// A Java getter that only its package sees isn't public API, read by its name.
class Sub : Counter() {
    inline fun read(): Int = count
}
fun main() { println(Sub().read()) }

// FILE: Counter.java
public class Counter {
    int getCount() { return 1; }
}
