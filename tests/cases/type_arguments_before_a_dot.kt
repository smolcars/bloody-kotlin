// NAMES:
class Outer<T> {
    class Nested
    inner class Inner
    companion object { fun f() = 1 }
}

fun qualifiers() {
    Outer<Int>.Nested()
    Outer<Int>.Inner()
    Outer<Int>.missing
    Outer<Int>.missing()
    Outer<Int>.Companion.f()
    Outer<Int>.f()
    Unit<Int>.missing
    kotlin.collections<Int>.emptyList<Int>()
}
