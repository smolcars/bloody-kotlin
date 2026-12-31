// CASE: properties
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun dec(): Counter { println("dec $n"); return Counter(n - 1) }
}

open class Base {
    open var x = Counter(5)
        get() { println("get ${field.n}"); return field }
        set(value) { println("set ${value.n}"); field = Counter(value.n * 2) }
}

class Child : Base() {
    fun run() {
        --this.x
        ++x
        this.x--
        x++
        println((--this.x).n)
        println((x++).n)
        val discard: () -> Unit = { --x }
        discard()
    }
}

val base = Base()
fun receiver(): Base { println("receiver"); return base }
fun maybe(there: Boolean): Base? { println("maybe $there"); return if (there) base else null }

var Base.extension: Counter
    get() { println("extension get"); return x }
    set(value) { println("extension set"); x = value }

var top = Counter(1)
    get() { println("top get"); return field }
    set(value) { println("top set"); field = value }

fun main() {
    Child().run()
    --receiver().x
    receiver().x++
    println((++receiver().x).n)
    --maybe(true)?.x
    --maybe(false)?.x
    maybe(true)?.x++
    println((++maybe(true)?.x)?.n)
    ++base.extension
    --top
    top--
    val last: Unit = if (top.n > 0) { --top; Unit } else { ++top; Unit }
    println(last)
}

// CASE: getter that throws
class Counter {
    operator fun dec() = Counter()
}

class Limited {
    var reads = 0
    var x: Counter
        get() { if (reads++ == 1) error("second read"); return Counter() }
        set(value) { println("set") }
}

fun main() {
    try {
        --Limited().x
        println("not reached")
    } catch (e: IllegalStateException) {
        println(e.message)
    }
    Limited().x--
    println("postfix reads once")
}

// CASE: other operands
operator fun String.inc() = this + "+"
operator fun Int?.dec(): Int? = (this ?: 0).minus(1)

class Delegate {
    var value = "v"
    operator fun getValue(owner: Any?, property: Any?): String { println("get $value"); return value }
    operator fun setValue(owner: Any?, property: Any?, new: String) { println("set $new"); value = new }
}

class Elements {
    var value = "e"
    operator fun get(i: Int): String { println("get $i"); return value }
    operator fun set(i: Int, new: String) { println("set $i"); value = new }
}

var number: Int? = null
    get() { println("number get $field"); return field }
    set(value) { println("number set $value"); field = value }

var plain = 1
    get() { println("plain get"); return field }
    set(value) { println("plain set"); field = value }

fun main() {
    var delegated by Delegate()
    ++delegated
    delegated++
    var local = "l"
    ++local
    local++
    println(local)
    val elements = Elements()
    ++elements[0]
    elements[1]++
    --number
    number--
    --plain
    plain--
}

// CASE: super
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun dec(): Counter { println("dec $n"); return Counter(n - 1) }
    operator fun plus(more: Int) = Counter(n + more)
}

open class Base {
    open var x = Counter(5)
        get() { println("base get ${field.n}"); return field }
        set(value) { println("base set ${value.n}"); field = Counter(value.n * 2) }
}

interface Other {
    var x: Counter
        get() { println("other get"); return Counter(1) }
        set(value) { println("other set ${value.n}") }
}

open class Child : Base(), Other {
    override var x = Counter(50)
        get() { println("child get ${field.n}"); return field }
        set(value) { println("child set ${value.n}"); field = value }

    fun run() {
        --super<Base>.x
        super<Base>.x++
        println((++super<Base>.x).n)
        println((super<Base>.x--).n)
        super<Base>.x += 3
        --super<Other>.x
        println((super<Other>.x++).n)
        val discard: () -> Unit = { --super<Base>.x }
        discard()
        Inner().run()
        --this.x
    }

    inner class Inner {
        fun run() {
            --super<Base>@Child.x
            println((super<Base>@Child.x++).n)
        }
    }
}

class Grandchild : Child() {
    override var x: Counter
        get() { println("wrong get"); return Counter(0) }
        set(value) { println("wrong set") }
}

fun main() {
    Child().run()
    Grandchild().run()
}

// CASE: protected super in nested code
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun plus(more: Int): Counter { println("plus $n"); return Counter(n + more) }
}

open class Base {
    protected open var x = Counter(1)
        get() { println("get ${field.n}"); return field }
        set(value) { println("set ${value.n}"); field = value }
}

inline fun here(run: () -> Unit) = run()

class Child : Base() {
    override var x = Counter(100)

    fun run() {
        here { ++super.x; super.x++; super.x += 2 }
        object : Runnable {
            override fun run() {
                ++super@Child.x
                super@Child.x += 5
                println((super@Child.x++).n)
            }
        }.run()
        val values = sequence {
            ++super@Child.x
            yield((++super@Child.x).n)
        }
        println(values.toList())
        println(x.n)
    }
}

fun main() { Child().run() }

// CASE: element of super
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun plus(more: Int): Counter { println("plus $n"); return Counter(n + more) }
}

class Counters {
    private val all = mutableMapOf<Int, Counter>()
    operator fun get(i: Int): Counter { println("get $i"); return all[i] ?: Counter(0) }
    operator fun set(i: Int, new: Counter) { println("set $i ${new.n}"); all[i] = new }
}

open class Base {
    open val counters = Counters()
        get() { println("counters"); return field }
}

fun <T> argument(x: T): T { println("argument $x"); return x }

class Child : Base() {
    override val counters = Counters()

    fun run() {
        ++super.counters[argument(1)]
        super.counters[argument(1)]++
        println((++super.counters[argument(1)]).n)
        super.counters[argument(2)] += argument(3)
    }
}

fun main() { Child().run() }

// CASE: overloads
open class Wide
class Narrow : Wide()
operator fun Wide.inc(): Narrow { println("inc"); return Narrow() }
operator fun Wide.plus(more: Any): Wide { println("plus Any"); return Narrow() }
operator fun Wide.plus(more: String): Wide { println("plus String"); return Narrow() }
fun show(x: Wide) = println("Wide")
fun show(x: Narrow) = println("Narrow")

open class Base {
    open var x = Wide()
        get() { println("get"); return field }
        set(value) { println("set"); field = value }
}

class Child : Base() {
    override var x = Wide()

    fun run() {
        ++super.x
        show(++super.x)
        show(super.x++)
        super.x += "text"
        super.x += 1
        var local = Wide()
        ++local
        show(local)
    }
}

fun main() { Child().run() }

// CASE: receivers that change
class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun plus(more: Int) = Counter(n + more)
}

class Holder(val name: String) {
    var onSet: () -> Unit = {}
    var x = Counter(1)
        get() { println("get $name"); return field }
        set(value) { println("set $name ${value.n}"); field = value; onSet() }
}

class Delegate(var holder: Holder) {
    operator fun getValue(owner: Any?, property: Any?): Holder { println("getValue"); return holder }
    operator fun setValue(owner: Any?, property: Any?, new: Holder) { holder = new }
}

var top = Holder("top")

fun parameter(holder: Holder) { ++holder.x }

fun main() {
    var a = Holder("a")
    a.onSet = { a = Holder("b") }
    ++a.x
    println(a.name)
    var c = Holder("c")
    c.onSet = { c = Holder("d") }
    println((++c.x).n)
    var e = Holder("e")
    e.x += run { e = Holder("f"); 5 }
    println(e.name)
    val once by Delegate(Holder("once"))
    ++once.x
    once.x++
    once.x += 2
    var changing by Delegate(Holder("changing"))
    println((++changing.x).n)
    val late by lazy { println("lazy"); Holder("late") }
    ++late.x
    var maybe: Holder? = Holder("maybe")
    if (maybe != null) { ++maybe.x; maybe.x++ }
    top.onSet = { top = Holder("other") }
    ++top.x
    for (each in listOf(Holder("each"))) ++each.x
    parameter(Holder("parameter"))
}

// CASE: implicit receivers and names
package app

class Counter(val n: Int) {
    operator fun inc(): Counter { println("inc $n"); return Counter(n + 1) }
    operator fun plus(more: Int) = Counter(n + more)
}

class Holder(val name: String) {
    var x = Counter(1)
        get() { println("get $name"); return field }
        set(value) { println("set $name ${value.n}"); field = value }
}

object Single { var x = Counter(1); object Deep { var x = Counter(1) } }
class Companion { companion object { var x = Counter(1) } }

val shared = Holder("shared")
val String.extension: Holder get() { println("extension"); return shared }
val top: Holder get() { println("top"); return shared }

class Scope {
    val own: Holder get() { println("own"); return shared }
    val Int.member: Holder get() { println("member"); return shared }

    fun run() {
        ++own.x
        own.x += 1
        with(1) {
            ++member.x
            member.x++
            println((++member.x).n)
        }
    }
}

fun String.run() {
    ++extension.x
    extension.x++
    extension.x += 1
    println((extension.x++).n)
    println((++extension.x).n)
}

fun main() {
    "".run()
    Scope().run()
    ++top.x
    ++app.top.x
    ++Single.x
    ++app.Single.x
    ++app.Single.Deep.x
    ++Companion.x
    println(Single.x.n)
    ++Java.x
    Java.x += 1
    println(Java.x.n)
}
// FILE: Java.java
package app;
public class Java { public static Counter x = new Counter(1); }

// CASE: receivers that are built-in properties
operator fun String.inc() = this + "!"

var kept = ""
var Int.x: String
    get() { println("get $this"); return "x" }
    set(value) { println("set $this $value") }
var Any?.y: String
    get() { println("get $this"); return kept }
    set(value) { println("set $this"); kept = value }

var count = 0
fun source(): String { println("source"); return "a".repeat(++count) }
fun char(): Char { println("char"); return 'a' + ++count }

enum class Kind { ONE, TWO }
fun kind(): Kind { println("kind"); return Kind.entries[++count % 2] }

class Text : CharSequence {
    override val length: Int get() { println("length"); return ++count }
    override fun get(index: Int) = 'a'
    override fun subSequence(startIndex: Int, endIndex: Int) = this
    fun run() { ++length.x; length.x += "+" }
}

class Items : ArrayList<Int>() {
    override val size: Int get() { println("size"); return ++count }
    fun run() { ++size.x; size.x++ }
}

fun main() {
    println(++source().length.x)
    source().length.x++
    source().length.x += "+"
    ++char().code.x
    char().code.x += "+"
    ++kind().ordinal.x
    ++kind().name.y
    ++listOf(source()).size.x
    ++arrayOf(source()).size.x
    ++mapOf(source() to 1).keys.y
    ++source()::class.y
    Text().run()
    Items().run()
    with(Text()) { ++length.x; println(++length.x) }
    with(Items()) { ++size.x; size.x += "+" }
    with(source()) { ++length.x }
    with(char()) { ++code.x }
}
