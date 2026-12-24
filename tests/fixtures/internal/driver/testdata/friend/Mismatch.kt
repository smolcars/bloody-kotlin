fun checkResult(value: Result<Unit>) = check(value.isSuccess)
fun take(x: Unit) = x
fun test() {
    checkResult(runCatching { 1 }) // ERROR type mismatch
    take(run { 2 }) // ERROR type mismatch
}
