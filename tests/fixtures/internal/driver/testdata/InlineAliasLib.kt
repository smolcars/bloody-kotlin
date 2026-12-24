package links

inline fun <T, R> Result<T>.chain(next: (T) -> Result<R>): Result<R> =
    map(next).fold({ it }, { Result.failure(it) })
