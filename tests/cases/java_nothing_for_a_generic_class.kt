// A `Nothing!` of Java is passed for a type with type parameters, which another argument tells.
fun <E> both(list: List<E>, e: E): E = e
fun <E> List<E>.ext(e: E): E = e
fun <E, T : List<E>> bounded(list: T, e: E): E = e

fun row(name: String, f: () -> Any?) {
    println(name + " " + try { f() } catch (e: Exception) { "thrown" })
}

fun main() {
    row("argument") { both(J.get<Nothing>(), 1) }
    row("receiver") { J.get<Nothing>().ext(1) }
    row("bounded") { bounded(J.get<Nothing>(), 1) }
}
// FILE: J.java
public class J {
    public static <T> T get() { return null; }
}
