// The right side of a Char's comparison can be a call that its Char decides, and that of an operator a value of a type parameter.
fun <T> cast(x: Any?): T = x as T
fun <T> id(x: T): T = x
fun <I : Int> ints(i: I) { println(1..id(i)); println(5.plus(id(i))); println(5 + id(i)); for (x in 1..id(i)) print(x); println(); println(7 * (if (i > 2) id(i) else 3)); println(5 < id(i)) }
fun <C : Char> chars(i: C) { println('a'..id(i)); println('b' < id(i)); println('b'.compareTo(id(i))) }
fun main() {
    println('b' < cast('c')); println('b' >= cast('c')); println('b'.compareTo(cast('c')))
    println('b' < (if (cast(true)) id('c') else 'a'))
    ints(3); chars('d')
    val m = HashMap<String, Char>(); m["a"] = 'z'
    println('b' < m["a"]!!); println('q' > m.getValue("a"))
}
