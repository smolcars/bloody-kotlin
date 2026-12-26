// REJECT: non-public-API field 'count'
// A Java field that only its package sees isn't public API.
inline fun count(counter: Counter): Int = counter.count
fun main() { println(count(Counter())) }

// FILE: Counter.java
public class Counter {
    int count = 1;
}
