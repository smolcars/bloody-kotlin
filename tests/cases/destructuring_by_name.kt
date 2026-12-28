// CASE: messages
// NAMES:
data class Person(val name: String, var age: Int)

class Box<T>(val item: T) {
    val size: Int get() = 1
}

class Lazy {
    val computed: String by lazy { "lazy" }
    var counter = 0
    val next: Int get() = ++counter
}

open class Base(val id: Int)
class Derived(id: Int, val extra: String) : Base(id)

val Person.initial: Char get() = name[0]

inline fun person(name: String) = Person(name, 42)

fun describe(b: Base): String {
    if (b is Derived) {
        (val extra) = b
        return "derived $extra"
    }
    return "base"
}

fun main() {
    val p = Person("Ann", 30)

    (val age, val name) = p
    println("$name $age")

    (var years = age, val who = name, val first = initial) = p
    years += 1
    println("$who $years $first")

    (val item: String) = Box("boxed")
    println(item)

    (val size, val i = item) = Box(7)
    println(size + i)

    val l = Lazy()
    (val computed, val _ = next, val n = next) = l
    println("$computed $n ${l.counter}")

    val [a, b] = p
    println("$a $b")

    var [c, d] = person("Bob")
    d += 1
    println("$c $d")

    [val e, var f: Int] = p
    f *= 2
    println("$e $f")

    val [_, onlyAge] = p
    println(onlyAge)

    val people = listOf(Person("Cy", 1), Person("Di", 2))
    for ((val name, val age) in people) print("$name=$age ")
    println()
    for ((val index, val who = value) in people.withIndex()) print("$index:${who.name} ")
    println()
    for ([x, y] in people) print("$x$y ")
    println()
    for ([val x, val y] in people) print("$y$x ")
    println()

    println(people.map { (val age) -> age * 10 })
    println(people.map { (val n = name, val age) -> "$n$age" })
    println(people.map { [nm, ag] -> "$ag$nm" })
    println(people.map { [val nm] -> nm.lowercase() })
    println(people.mapIndexed { i, (val name) -> "$i$name" })

    println(describe(Derived(1, "x")) + " " + describe(Base(2)))

    val m = mapOf("k" to 1)
    for ((val key, val value) in m) println("$key->$value")
}
// CASE: program
data class Person(val name: String, var age: Int)

class Box<T>(val item: T) {
    val size: Int get() = 1
}

class Lazy {
    val computed: String by lazy { "lazy" }
    var counter = 0
    val next: Int get() = ++counter
}

open class Base(val id: Int)
class Derived(id: Int, val extra: String) : Base(id)

val Person.initial: Char get() = name[0]

inline fun person(name: String) = Person(name, 42)

fun describe(b: Base): String {
    if (b is Derived) {
        (val extra) = b
        return "derived $extra"
    }
    return "base"
}

fun main() {
    val p = Person("Ann", 30)

    (val age, val name) = p
    println("$name $age")

    (var years = age, val who = name, val first = initial) = p
    years += 1
    println("$who $years $first")

    (val item: String) = Box("boxed")
    println(item)

    (val size, val i = item) = Box(7)
    println(size + i)

    val l = Lazy()
    (val computed, val _ = next, val n = next) = l
    println("$computed $n ${l.counter}")

    val [a, b] = p
    println("$a $b")

    var [c, d] = person("Bob")
    d += 1
    println("$c $d")

    [val e, var f: Int] = p
    f *= 2
    println("$e $f")

    val [_, onlyAge] = p
    println(onlyAge)

    val people = listOf(Person("Cy", 1), Person("Di", 2))
    for ((val name, val age) in people) print("$name=$age ")
    println()
    for ((val index, val who = value) in people.withIndex()) print("$index:${who.name} ")
    println()
    for ([x, y] in people) print("$x$y ")
    println()
    for ([val x, val y] in people) print("$y$x ")
    println()

    println(people.map { (val age) -> age * 10 })
    println(people.map { (val n = name, val age) -> "$n$age" })
    println(people.map { [nm, ag] -> "$ag$nm" })
    println(people.map { [val nm] -> nm.lowercase() })
    println(people.mapIndexed { i, (val name) -> "$i$name" })

    println(describe(Derived(1, "x")) + " " + describe(Base(2)))

    val m = mapOf("k" to 1)
    for ((val key, val value) in m) println("$key->$value")
}
// CASE: errors
// NAMES:
// ONLY OURS: Main.kt:17:10: INITIALIZER_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:17:17: INITIALIZER_TYPE_MISMATCH
data class D(val first: String, val second: Int) {
    fun fn() = 1
}

class N(val first: String) {
    private val priv = 1
}

fun f(d: D, n: N, nd: D?, ds: List<D>) {
    (val b, var second) = d
    (val c = third) = n
    (val fn) = d
    (val priv) = n
    (val first2 = first) = nd
    (val _) = d
    (val x: Int = first) = d
    (val first: Int) = d
    [val y, var z] = d
    var [y2, z2] = d
    second = 3
    b = ""
    y = ""
    for ([val i, val j] in ds) {}
    for ((val first3, val nope) in ds) {}
    ds.forEach { [k] -> }
    ds.forEach { (val k2 = first, val nope2) -> }
    val (a = first) = d
    public (val first4) = d
    if (true) { (val first5) }
}
// CASE: short form
// NAMES:
data class D(val first: String, val second: Int) {
    operator fun component3() = 3
}

class N(val first: String) {
    operator fun component1() = first
}

fun f(d: D, n: N, m: Map.Entry<String, Int>, ds: List<D>) {
    val (first, second) = d
    val (second2, first2) = d
    val (_, s) = d
    val (a, b, c) = d
    val (x) = n
    val (key, value) = m
    val (value2) = m
    for ((first, nope) in ds) {}
    ds.forEach { (f, second) -> }
    val [p, q] = d
    println("$first $second $second2 $first2 $s $a $b $c $x $key $value $value2 $p $q")
}
// CASE: short form of other names
// NAMES: -Xname-based-destructuring=name-mismatch
data class D(val first: String, val second: Int) {
    operator fun component3() = 3
}

class N(val first: String) {
    operator fun component1() = first
}

fun f(d: D, n: N, m: Map.Entry<String, Int>, ds: List<D>) {
    val (first, second) = d
    val (second2, first2) = d
    val (_, s) = d
    val (a, b, c) = d
    val (x) = n
    val (key, value) = m
    val (value2) = m
    for ((first, nope) in ds) {}
    ds.forEach { (f, second) -> }
    val [p, q] = d
    println("$first $second $second2 $first2 $s $a $b $c $x $key $value $value2 $p $q")
}
