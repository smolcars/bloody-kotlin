// CASE: mismatch
// REJECT: type mismatch
fun checkResult(value: Result<Unit>) = check(value.isSuccess)
fun take(x: Unit) = x
fun test() {
    checkResult(runCatching { 1 })
    take(run { 2 })
}
// CASE: unused values
// MESSAGES:
fun checkResult(value: Result<Unit>) = check(value.isSuccess)
fun consume(f: () -> Unit) = f()
fun test() {
    checkResult(runCatching { println(1); Unit })
    consume { println(1); Unit }
    consume { Unit }
    consume { 123 }
}
