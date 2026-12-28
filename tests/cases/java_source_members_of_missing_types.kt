// REJECT: unresolved reference: missing
// The members of a Java source that name no missing class can be used. Without the one error javac would refuse the source.
// FILE: J.java
import java.util.List;
import nowhere.Gone;
public class J<T> extends Base implements Runnable {
    public static final int MAX = 3;
    protected List<String> names;
    public Gone field;
    public Absent get(Absent a) { return a; }
    public int n = 2;
    public void run() {}
    public <R> R map(T value, R fallback) { return fallback; }
}
class Base {}
// FILE: Main.kt
class Uses(val j: J<String>) {
    fun f(): Int = j.n + J.MAX + j.map("a", 1)
}
fun start(r: Runnable) = r.run()
fun use() = start(J<Int>())
fun wrong() = missing
