fun checkResult(value: Result<Unit>) = check(value.isSuccess)
fun consume(f: () -> Unit) = f()
fun test() {
    checkResult(runCatching { println(1); Unit })
    consume { println(1); Unit }
    consume { Unit }
    consume { 123 }
}
