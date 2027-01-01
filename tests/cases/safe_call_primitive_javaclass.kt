// Safe-call chains whose non-safe result is a non-null primitive unbox to a primitive before `?.javaClass`,
// yielding the primitive `TYPE` class (`long`, `int`, etc.), while bare nullable primitives, nullable members,
// and non-safe erased generics keep their boxed `Class`.

// CASE: reported Pair<Long, Byte>?
fun main() {
    val p: Pair<Long, Byte>? = Pair(1L, 2.toByte())
    val n: Pair<Long, Byte>? = null
    println(p?.first?.javaClass)
    println(p?.second?.javaClass)
    println(n?.first?.javaClass)
}

// CASE: all eight primitives via safe-call generic Pair
fun main() {
    val p1: Pair<Boolean, Byte>? = Pair(true, 1.toByte())
    val p2: Pair<Short, Char>? = Pair(2.toShort(), 'a')
    val p3: Pair<Int, Long>? = Pair(3, 4L)
    val p4: Pair<Float, Double>? = Pair(5.0f, 6.0)
    println("${p1?.first?.javaClass} ${p1?.second?.javaClass}")
    println("${p2?.first?.javaClass} ${p2?.second?.javaClass}")
    println("${p3?.first?.javaClass} ${p3?.second?.javaClass}")
    println("${p4?.first?.javaClass} ${p4?.second?.javaClass}")
    val pn: Pair<Double, Long>? = null
    println("${pn?.first?.javaClass} ${pn?.second?.javaClass}")
}

// CASE: all eight primitives via safe-call concrete property
class Prims(
    val z: Boolean = true, val b: Byte = 1, val s: Short = 2, val c: Char = 'a',
    val i: Int = 3, val l: Long = 4L, val f: Float = 5f, val d: Double = 6.0,
)

fun main() {
    val h: Prims? = Prims()
    val n: Prims? = null
    println("${h?.z?.javaClass} ${h?.b?.javaClass} ${h?.s?.javaClass} ${h?.c?.javaClass}")
    println("${h?.i?.javaClass} ${h?.l?.javaClass} ${h?.f?.javaClass} ${h?.d?.javaClass}")
    println("${n?.l?.javaClass} ${n?.d?.javaClass}")
}

// CASE: unsigned types via safe-call and bare nullable
class UHolder(val ub: UByte = 1u, val us: UShort = 2u, val ui: UInt = 3u, val ul: ULong = 4uL)

fun main() {
    val p1: Pair<UByte, UShort>? = Pair(1u, 2u)
    val p2: Pair<UInt, ULong>? = Pair(3u, 4uL)
    val h: UHolder? = UHolder()
    val u: UInt? = 7u
    val ul: ULong? = 8uL
    println("${p1?.first?.javaClass} ${p1?.second?.javaClass}")
    println("${p2?.first?.javaClass} ${p2?.second?.javaClass}")
    println("${h?.ub?.javaClass} ${h?.us?.javaClass} ${h?.ui?.javaClass} ${h?.ul?.javaClass}")
    println("${u?.javaClass} ${ul?.javaClass}")
}

// CASE: nullable primitive members behind safe call stay boxed
class Box<T>(val x: T)
class HoldN(val nl: Long?, val ni: Int?)

fun main() {
    val p: Pair<Long?, Byte?>? = Pair(1L, 2.toByte())
    val b: Box<Int?>? = Box(3)
    val h: HoldN? = HoldN(4L, 5)
    println("${p?.first?.javaClass} ${p?.second?.javaClass}")
    println("${b?.x?.javaClass} ${h?.nl?.javaClass} ${h?.ni?.javaClass}")
}

// CASE: bare nullable primitives stay boxed
fun main() {
    val z: Boolean? = true
    val b: Byte? = 1
    val s: Short? = 2
    val c: Char? = 'a'
    val i: Int? = 3
    val l: Long? = 4L
    val f: Float? = 5f
    val d: Double? = 6.0
    println("${z?.javaClass} ${b?.javaClass} ${s?.javaClass} ${c?.javaClass}")
    println("${i?.javaClass} ${l?.javaClass} ${f?.javaClass} ${d?.javaClass}")
}

// CASE: chained safe calls ending in primitive vs nullable primitive
class Leaf(val x: Long, val nx: Long?)
class Deep(val leaf: Leaf)

fun main() {
    val d: Deep? = Deep(Leaf(1L, 2L))
    val dn: Deep? = null
    println("${d?.leaf?.x?.javaClass} ${d?.leaf?.nx?.javaClass} ${dn?.leaf?.x?.javaClass}")
}

// CASE: safe method calls returning primitive vs nullable primitive
fun main() {
    val xs: List<Long>? = listOf(1L)
    val n: Int? = 5
    val fn: (() -> Long)? = { 9L }
    val fnN: (() -> Long?)? = { 9L }
    println("${xs?.get(0)?.javaClass} ${xs?.firstOrNull()?.javaClass}")
    println("${n?.inc()?.javaClass} ${n?.let { it }?.javaClass} ${n?.let { it as Int? }?.javaClass}")
    println("${fn?.invoke()?.javaClass} ${fnN?.invoke()?.javaClass}")
}

// CASE: Java primitive vs boxed getters behind safe call
fun main() {
    val j: JPrim? = JPrim()
    val jn: JPrim? = null
    println("${j?.primLong?.javaClass} ${j?.boxedLong?.javaClass} ${j?.primInt?.javaClass} ${j?.boxedInt?.javaClass}")
    println("${jn?.primLong?.javaClass} ${jn?.boxedLong?.javaClass}")
}
// FILE: JPrim.java
public class JPrim {
    public long getPrimLong() { return 1L; }
    public Long getBoxedLong() { return 1L; }
    public int getPrimInt() { return 2; }
    public Integer getBoxedInt() { return 2; }
}

// CASE: String? and object types
fun main() {
    val s: String? = "hi"
    val sn: String? = null
    val p: Pair<String, Any>? = Pair("a", 1)
    println("${s?.javaClass} ${sn?.javaClass} ${p?.first?.javaClass} ${p?.second?.javaClass}")
}

// CASE: type parameters unconstrained and bounded
fun <T> bare(x: T?) = x?.javaClass
fun <T : Long> bounded(x: T?) = x?.javaClass
fun <T : Number> inPair(p: Pair<T, Int>?) = p?.first?.javaClass

fun main() {
    println("${bare<Long>(1L)} ${bare<Int>(2)} ${bare<String>("a")} ${bare<Long>(null)}")
    println("${bounded(1L)} ${bounded<Long>(null)}")
    println("${inPair(Pair(1L, 2))} ${inPair(Pair(3, 4))}")
}

// CASE: smart casts and !! on nullable primitives
fun main() {
    val x: Long? = 1L
    val i: Int? = 2
    val a: Any? = 3L
    if (x != null) println("${x.javaClass} ${x?.javaClass}")
    if (i != null) println("${i.javaClass} ${i?.javaClass}")
    if (a is Long) println(a.javaClass)
    println("${x!!.javaClass} ${i!!.javaClass}")
}

// CASE: non-safe .javaClass on primitive, generic, and platform values
class Box<T>(val x: T)

fun main() {
    val l = 1L
    val i = 2
    val p = Pair(1L, 2.toByte())
    val b = Box(3)
    val j = JPrim()
    println("${l.javaClass} ${i.javaClass} ${p.first.javaClass} ${b.x.javaClass}")
    println("${j.primLong.javaClass} ${j.boxedLong.javaClass}")
}
// FILE: JPrim.java
public class JPrim {
    public long getPrimLong() { return 1L; }
    public Long getBoxedLong() { return 1L; }
}

// CASE: bound and unbound ::class.java
fun main() {
    val l = 1L
    val ln: Long? = 2L
    val p: Pair<Long, Byte>? = Pair(1L, 2.toByte())
    println("${Long::class.java} ${l::class.java} ${p?.first?.let { it::class.java }} ${ln?.let { it::class.java }}")
    println("${UInt::class.java} ${1u::class.java} ${String::class.java} ${"a"::class.java}")
}

// CASE: if and elvis yielding nullable primitive before ?.javaClass
fun pick(c: Boolean): Long? = if (c) 1L else null

fun main() {
    val c = true
    val n: Long? = 2L
    println("${(if (c) 1L else null)?.javaClass} ${(n ?: null)?.javaClass} ${pick(c)?.javaClass}")
}

// CASE: parenthesized safe-call primitive before ?.javaClass
class Box<T>(val x: T)

fun main() {
    val p: Pair<Long, Byte>? = Pair(1L, 2.toByte())
    val b: Box<Int>? = Box(3)
    println("${(p?.first)?.javaClass} ${((b?.x))?.javaClass}")
}

// CASE: safe-call primitive evaluates receiver once
var count = 0
fun makePair(): Pair<Long, Double>? {
    count++
    return Pair(1L, 2.0)
}

fun main() {
    println("${makePair()?.first?.javaClass} ${makePair()?.second?.javaClass} $count")
}
