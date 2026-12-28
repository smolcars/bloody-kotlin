// kotlinc: -Xlocal-type-aliases

// A call of a built-in type's name goes past a local typealias
// whose type has no constructor for it.
class Number(val value: Int)

fun function(): Int {
    typealias String = () -> Unit
    return String().length
}

fun primitive(): Int {
    typealias String = Int
    return String().length
}

fun otherArguments(): Int {
    typealias String = Number
    return String().length + String(3).value
}

fun library(): kotlin.String {
    typealias String = java.io.File
    return "[" + String() + "] " + String("a/b").name
}

fun same(): kotlin.String {
    typealias String = kotlin.String
    typealias Char = kotlin.Char
    typealias Int = kotlin.Int
    return "[" + String() + "] " + String(charArrayOf('c')) + Char(66) + Int.MAX_VALUE
}

fun main() {
    println(function())
    println(primitive())
    println(otherArguments())
    println(library())
    println(same())
}
