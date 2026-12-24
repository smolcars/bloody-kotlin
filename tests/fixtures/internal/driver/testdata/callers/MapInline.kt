class Box<T>(val value: T)
inline fun <T, R> Box<T>.mapValue(transform: (T) -> R): Box<R> =
    Box(transform(value))
