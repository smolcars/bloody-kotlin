package verify

import androidx.compose.runtime.mutableIntStateOf
import app.cachedContent
import app.uncachedReader
import lib.drive

fun main() {
    val frame = mutableIntStateOf(0)
    val visits = mutableListOf<Int>()
    var previous: app.CachedContent? = null
    drive(listOf({ frame.intValue++ }, { frame.intValue++ })) {
        // Reuse the cached wrapper until the key changes.
        val key = if (frame.intValue < 2) "first" else "second"
        val entry = cachedContent(key)
        if (previous != null) check((previous === entry) == (key == "first"))
        previous = entry
        entry.render(key)
        check(uncachedReader(key).read() == key)
        visits.add(frame.intValue)
    }
    // The pinned runtime recomposes once before the first change.
    check(visits == listOf(0, 0, 1, 2)) { "visits=$visits" }
}
