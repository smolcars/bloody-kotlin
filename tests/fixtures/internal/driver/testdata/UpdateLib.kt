package effects
class Store<T>(var value: T?)
suspend inline fun <T> update(
    state: Store<T>,
    transform: (Throwable) -> Throwable = { it },
    run: suspend () -> Result<T>
): Result<T> {
    val previous = state.value
    state.value = null
    return run().fold(
        { state.value = it; Result.success(it) },
        { state.value = previous; Result.failure(transform(it)) }
    )
}
