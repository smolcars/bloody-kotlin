package app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisallowComposableCalls
import androidx.compose.runtime.remember

class CachedContent(val render: @Composable (String) -> Unit)

// The calculation of a cache entry cannot use the caller's slots.
// A second composition with the same key must see the wrapper again.
@Composable
fun cachedContent(key: String): CachedContent = remember(key, key.length) {
    CachedContent { value -> check(value == key) }
}

// A regular closure inside a source inline calculation must not use
// the Composer either, even when a second inline call surrounds it.
private inline fun <T> calculate(block: @DisallowComposableCalls () -> T): T = block()

class Reader(val read: () -> String)

@Composable
fun uncachedReader(key: String): Reader = calculate {
    run { Reader { key } }
}
