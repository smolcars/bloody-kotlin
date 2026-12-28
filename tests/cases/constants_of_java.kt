// FILE: lib/Platform.java
public final class Platform {
    public static final String TAG = "ok";
    public static final String DYNAMIC = System.getenv("NON_EXISTENT_KEY");
}
// FILE: Main.kt
// CASE: smart cast by a constant
class Event(val tag: String, val value: Int)
fun read(e: Event?): Int = when (e?.tag) {
    Platform.TAG -> e.value
    else -> 0
}
fun main() {
    check(read(null) == 0)
    check(read(Event("ok", 2)) == 2)
}
// CASE: no constant
// REJECT: nullable receiver
fun bad(e: String?): Int = when (e?.trim()) {
    Platform.DYNAMIC -> e.length
    else -> 0
}
