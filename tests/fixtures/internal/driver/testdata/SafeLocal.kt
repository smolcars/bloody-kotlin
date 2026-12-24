fun inspect(input: String?) {
    var calls = 0
    fun String.sizeWith(add: Int = 2): Int = length + add
    fun String.touch() { calls += length }
    val n = input?.sizeWith(++calls)
    check(n == (if (input == null) null else input.length + 1))
    check(input?.sizeWith() == input?.length?.plus(2))
    input?.touch()
    check(calls == if (input == null) 0 else input.length + 1)
}
fun main() {
    inspect(null)
    inspect("abc")
}
