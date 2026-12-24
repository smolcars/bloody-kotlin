fun count(n: Int) = n
fun test(count: Int) {
    val callback: () -> Int = ::count // ERROR type mismatch
}
