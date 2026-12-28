// CASE: two characters
// NAMES:
val e = 'ab
// CASE: an argument
// NAMES:
fun test(c: Char) {}
fun f() { test('a) }
// CASE: only the quote
// NAMES:
fun test(c: Char) {}
fun f() {
    test('
}
