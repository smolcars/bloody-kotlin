// CASE: useless cast in collection literal
// NAMES: -XXLanguage:+CollectionLiterals
fun foo(x: Any, y: List<String>) { }
fun foo(x: Any, y: Set<Char>) { }
fun test(z: Any, t: Any, c: Char) {
    foo([z as Char], [z])
    foo([if (true) t as Char else return], [t])
    foo([c as Char], [c])
}
// CASE: vararg nothing of mismatched literal
// NAMES: -XXLanguage:+CollectionLiterals
class MyList<T> {
    companion object {
        operator fun <T> of(vararg vals: T): MyList<T> = MyList<T>()
    }
}
fun test() {
    val a: MyList<Nothing> = []
    val b: MyList<Nothing> = ["1", "2"]
    val c: MyList<String> = ["1", "2"]
}
