// NAMES:
import kotlin.reflect.typeOf

inline fun <reified T> bar() { baz<T>() }
inline fun <reified T> baz() { typeOf<Set<T>>() }

fun <T : Comparable<T>> foo() {
    bar<List<T>>()
    baz<List<T>>()
}

fun <T : Comparable<U>, U : Comparable<T>> mutual() = typeOf<Pair<T, U>>()
