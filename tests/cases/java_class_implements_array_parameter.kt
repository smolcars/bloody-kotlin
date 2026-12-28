// FILE: lib/Sink.kt
interface Sink {
    fun send(names: Array<String>): String
}
// FILE: lib/Base.java
public abstract class Base implements Sink {
    public String send(String[] names) { return names[0]; }

    public static abstract class Partial implements Sink {
        public String send(Integer[] ids) { return "other"; }
    }
}
// FILE: Main.kt
// CASE: array of strings
class Client : Base()
fun main() {
    val sink: Sink = Client()
    check(sink.send(arrayOf("name")) == "name")
}
// CASE: array of another type
// REJECT: does not implement abstract member
class Wrong : Base.Partial()
