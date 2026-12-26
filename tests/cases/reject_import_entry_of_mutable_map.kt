// REJECT: Entry
// Kotlin's MutableMap has a MutableEntry only, java.util.Map an Entry.
import kotlin.collections.MutableMap.Entry

fun f(e: Entry<Int, String>) = e.key
