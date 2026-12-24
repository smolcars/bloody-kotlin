fun <T> collect(block: () -> T) = block()
fun takeLong(value: Long) = value
fun fromLong(flag: Boolean): Long {
    val count = collect {
        if (flag) runCatching { 12L }.getOrElse { -1 } else -1
    }
    return takeLong(count)
}
fun fallback(): Long {
    val n = runCatching { 10L }.getOrElse { -1 }
    return takeLong(n)
}
fun main() {
    check(fromLong(true) == 12L && fromLong(false) == -1L)
    check(fallback() == 10L)
}
