// A `toString()` or `subSequence()` of Java that returns null: kotlinc checks its result unless the static type is one that Kotlin has a class for.
// FILE: J.java
public class J implements CharSequence, Comparable<J> {
    public static final String CONSTANT = "constant";
    public int length() { return 1; }
    public char charAt(int i) { return 'a'; }
    public CharSequence subSequence(int from, int to) { return null; }
    public int compareTo(J other) { return 0; }
    public String toString() { return null; }
    public static J get() { return new J(); }
}
// CASE: what is checked
// FILE: Main.kt
private fun String.own() = "own ${(this as String?)?.length}"
private inline fun String.copied() = "copied ${(this as String?)?.length}"
private fun CharSequence.part() = "part ${(this as CharSequence?)?.length}"
private fun taken(s: String) = "taken ${(s as String?)?.length}"
private fun result(s: CharSequence): String = s.toString()
private fun resultOfJava(j: J): String = j.toString()
private fun J.twice() = (toString() as String?)?.length
fun shown(name: String, f: () -> Any?) = println("$name: ${try { f() } catch (e: Exception) { "${e.javaClass.simpleName} ${e.message}" }}")
fun main() {
    val j = J.get()
    val chars: CharSequence = j
    val comparable: Comparable<J> = j
    val any: Any = j
    shown("chars") { chars.toString().own() }
    shown("chars, copied") { chars.toString().copied() }
    shown("chars, taken") { taken(chars.toString()) }
    shown("chars, result") { result(chars) }
    shown("chars, variable") { val s = chars.toString(); s.own() }
    shown("comparable") { comparable.toString().own() }
    shown("any") { any.toString().own() }
    shown("java") { j.toString().own() }
    shown("java, copied") { j.toString().copied() }
    shown("java, taken") { taken(j.toString()) }
    shown("java, result") { resultOfJava(j) }
    shown("java, twice") { j.twice() }
    shown("part") { chars.subSequence(0, 1).part() }
    shown("part, variable") { val s = chars.subSequence(0, 1); s.part() }
    shown("part, safe") { chars.subSequence(0, 1)?.length }
    shown("part of java") { j.subSequence(0, 1).part() }
    shown("name") { Thread.State.NEW.name.own() + (Thread.State.NEW as Enum<*>).name.copied() }
    shown("constant") { J.CONSTANT.own() + J.CONSTANT.copied() + taken(J.CONSTANT) }
}

// CASE: a safe call on what Kotlin declares isn't needed
// NAMES:
// FILE: Main.kt
fun lengths(chars: CharSequence, j: J, state: Enum<*>) {
    println(chars.subSequence(0, 1)?.length)
    println(chars.toString()?.length)
    println(state.name?.length)
    println(j.subSequence(0, 1)?.length)
    println(j.toString()?.length)
}
