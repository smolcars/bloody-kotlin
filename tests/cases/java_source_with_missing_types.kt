// REJECT: unresolved reference: missing
// The Java source names classes that don't exist, in every place that can name one.
// FILE: q/J.java
package q;
import nowhere.Gone;
import nowhere.all.*;
public class J extends Gone implements Lost<String> {
    public Gone field;
    public Lost<Gone[]> list;
    public Unknown.Inner get(Absent a) throws Vanished { return null; }
    public int n = 2;
}
// FILE: Main.kt
import q.J

fun main() {
    val j = J()
    println(j.n)
    println(j.missing)
}
