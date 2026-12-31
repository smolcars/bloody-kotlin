// The element that a member of a builder's list gives in a branch of an `if` or a `when` whose value isn't used, or that is compared. At the end of a lambda that returns `Unit`, the element is one too if nothing before says otherwise.
// CASE: the first branch makes it a Unit
// REJECT: inferred type is Int but Unit was expected
fun ifElse(b: Boolean) = buildList { if (b) removeAt(0) else add(42) }
fun blocks(b: Boolean) = buildList {
    if (b) {
        println()
        removeAt(0)
    } else {
        println()
        add(42)
    }
}
fun read(b: Boolean) = buildList { if (b) get(0) else add(42) }
fun index(b: Boolean) = buildList { if (b) this[0] else add(42) }
fun ofSet(b: Boolean) = buildSet { if (b) iterator().next() else add(42) }
class Box<T> {
    fun give(): T = TODO()
    fun take(value: T) {}
}
fun <T> box(f: Box<T>.() -> Unit): Box<T> = Box<T>().apply(f)
fun ofBox(b: Boolean) = box { if (b) give() else take(42) }
fun whenElse(b: Boolean) = buildList { when { b -> removeAt(0); else -> add(42) } }
fun subject(b: Boolean) = buildList { when (b) { true -> removeAt(0); false -> add(42) } }
fun withoutElse(b: Boolean) = buildList { when { b -> removeAt(0); !b -> add(42) } }
fun nested(b: Boolean) = buildList { if (b) { if (!b) removeAt(0) } else add(42) }
fun whenInIf(b: Boolean) = buildList { if (b) { when { !b -> removeAt(0); else -> 3 } } else add(42) }
fun ofOuter(b: Boolean) = buildList { if (b) add(1); add(buildList { if (b) removeAt(0) else this.add(42) }) }
fun ofInnerLambda(b: Boolean) = buildList { listOf(1).forEach { if (b) removeAt(0) else add(42) }; add(3) }
fun main() {}
// CASE: a Unit is no argument for an Int
// REJECT: inferred type is Unit but Int was expected
fun consume(i: Int) {}
fun argument(b: Boolean) = buildList { if (b) removeAt(0) else consume(removeAt(0)) }
fun variable(b: Boolean) = buildList { when { b -> removeAt(0); else -> { val i: Int = removeAt(0) } } }
fun main() {}
// CASE: a comparison with an element that isn't what comes later
// REJECT: incompatible types Unit and Int
// REJECT: incompatible types String and Int
// REJECT: operator '==' cannot be applied to Unit and Int
// REJECT: operator '==' cannot be applied to Long and Int
// REJECT: identity equality for arguments of types 'Int' and 'String' is prohibited
fun subject(b: Boolean) = buildList { when (removeAt(0)) { 3 -> removeAt(0); else -> 4 } }
fun variable() = buildList { when (val x = removeAt(0)) { 3 -> println() }; add("s") }
fun condition() = buildList { if (removeAt(0) == 3) removeAt(0) else 4 }
fun long() = buildList { if (removeAt(0) == 3) println(); add(1L) }
fun identity() = buildList { if (removeAt(0) === "s") println(); add(1) }
fun main() {}
// CASE: a comparison with an element that may be equal
fun <T> parameter(t: T) = buildList { add(t); if (last() == 3) println("equal"); when (last()) { 3 -> println("equal") } }
fun main() {
    println(buildList { if (firstOrNull() == 3) println("no"); add(3); if (last() == 3) println("yes") })
    println(buildList { when (firstOrNull()) { 3, null -> println("none") }; add(3); add(null) })
    println(buildList { when (firstOrNull()) { 3 -> println("no"); "s" -> println("no") }; add(1); add("s") })
    println(buildList { val x = firstOrNull(); if (x is Int && x == 3) println("no"); add(0 as Any) })
    println(buildMap { if (get("a") == 3) println("no"); put("a", 3) })
    println(parameter(3))
    println(smartCasts("x", Holder("x")))
    println(bounded(false))
}
class Holder(val value: Any)
fun smartCasts(x: Any, holder: Holder) = buildList {
    if (x is String) when (firstOrNull()) { x -> println("no") }
    if (x is String && firstOrNull() == x) println("no")
    if (holder.value is String) when (firstOrNull()) { holder.value -> println("no") }
    if (holder.value is String && firstOrNull() == holder.value) println("no")
    add(1)
}
fun bounded(b: Boolean) = buildList { if (b) { val i: Int = removeAt(0); if (b) removeAt(0) else (removeAt(0) == 3) } }
// CASE: what tells the element before, or another place, keeps it
inline fun <reified T> show(name: String, f: (Boolean) -> List<T>) {
    for (b in listOf(true, false)) println("$name $b ${T::class.simpleName} ${null is T} " + try { f(b) } catch (e: IndexOutOfBoundsException) { "none" })
}
fun explicit(b: Boolean) = buildList<Int> { if (b) removeAt(0) else add(42) }
fun whenExplicit(b: Boolean) = buildList<Int> { when { b -> removeAt(0); else -> add(42) } }
fun returned(b: Boolean): List<Int> = buildList { if (b) removeAt(0) else add(42) }
fun before(b: Boolean) = buildList { add(1); if (b) removeAt(0) else add(42) }
fun whenBefore(b: Boolean) = buildList { add(1); when { b -> removeAt(0); else -> add(42) } }
fun swapped(b: Boolean) = buildList { if (!b) add(42) else removeAt(0) }
fun whenSwapped(b: Boolean) = buildList { when { !b -> add(42); else -> removeAt(0) } }
fun after(b: Boolean) = buildList { if (b) removeAt(0) else add(42); add(1) }
fun whenAfter(b: Boolean) = buildList { when { b -> removeAt(0); else -> add(42) }; add(1) }
fun used(b: Boolean) = buildList { val x = if (b) removeAt(0) else 3; add(x) }
fun whenUsed(b: Boolean) = buildList { add(1); val x = when { b -> removeAt(0); else -> 3 }; add(x) }
fun ofElvis(b: Boolean) = buildList { if (b) removeAt(0) ?: error("empty") else add(42) }
fun aroundTry(b: Boolean) = buildList { try { if (b) removeAt(0) else add(42) } finally { } }
fun inLoop(b: Boolean) = buildList { for (i in 0..1) if (b) removeAt(0) else add(42) }
fun main() {
    show("explicit") { explicit(it) }
    show("whenExplicit") { whenExplicit(it) }
    show("returned") { returned(it) }
    show("before") { before(it) }
    show("whenBefore") { whenBefore(it) }
    show("swapped") { swapped(it) }
    show("whenSwapped") { whenSwapped(it) }
    show("after") { after(it) }
    show("whenAfter") { whenAfter(it) }
    show("used") { used(it) }
    show("whenUsed") { whenUsed(it) }
    show("ofElvis") { ofElvis(it) }
    show("aroundTry") { aroundTry(it) }
    show("inLoop") { inLoop(it) }
}
// CASE: a Unit list gives way to the list around it
inline fun <reified T> show(name: String, list: Collection<T>) = println("$name ${T::class.simpleName} $list")
fun ifElse(b: Boolean) = buildList { add(buildList { if (b) removeAt(0) else add(42) }) }
fun whenElse(b: Boolean) = buildList { add(1); add(buildList { when { b -> removeAt(0); else -> add(42) } }) }
fun text(b: Boolean) = buildList<Any> { add(buildList { if (b) removeAt(0) else add("s") }) }
fun ofNull(b: Boolean) = buildList { add(buildList { if (b) removeAt(0) else add(null) }) }
fun ofCall(b: Boolean) = buildList { add(buildList { if (b) removeAt(0) else add(listOf(1)) }) }
fun branches(b: Boolean) = buildList { add(buildList { if (b) removeAt(0) else add(if (b) 1 else 2) }) }
fun lambda(b: Boolean) = buildList { add(buildList { if (b) removeAt(0) else add { 3 } }.size) }
fun ofSet(b: Boolean) = buildSet { add(buildSet { if (b) iterator().next() else add(42) }) }
fun threeDeep(b: Boolean) = buildList { add(buildList { add(buildList { if (b) removeAt(0) else add(42) }) }) }
fun declared(b: Boolean) = buildList { add(buildList { if (b) { val u: Unit = removeAt(0) }; add(42) }) }
fun ordinary(b: Boolean) = mutableListOf<Any>().apply { add(buildList { if (b) removeAt(0) else add(42) }) }
// These stay in the inner list.
fun ofUnit(b: Boolean) = buildList { add(3); add(buildList { if (b) removeAt(0) else add(Unit) }) }
fun before(b: Boolean) = buildList { add(buildList { add(1); if (b) removeAt(0) else add(42) }) }
fun explicit(b: Boolean) = buildList { add(buildList<Int> { if (b) removeAt(0) else add(42) }) }
fun expected(b: Boolean): List<List<Int>> = buildList { add(buildList { if (b) removeAt(0) else add(42) }) }
fun swapped(b: Boolean) = buildList { add(buildList { if (!b) add(42) else removeAt(0) }) }
fun long(b: Boolean) = buildList { add(buildList { if (b) { val l: Long = removeAt(0) }; add(42) }) }
fun open() = buildList { add(buildList { add { 3 } }.size) }
fun lists(b: Boolean) = buildList { add(buildList { if (b) { val l: List<Any> = removeAt(0) }; add(listOf(1)) }) }
fun nullableLong(b: Boolean) = buildList { add(buildList { if (b) { val l: Long? = removeAt(0) }; add(if (b) null else 1) }) }
fun nullableLongOfWhen(b: Boolean) = buildList { add(buildList { if (b) { val l: Long? = removeAt(0) }; add(when { b -> null; else -> 1 }) }) }
fun interface Consumer<T> { fun accept(value: T) }
class Outer {
    fun act(block: () -> Unit) = println("outer act")
    fun handle(f: (String) -> Unit) = println("outer handle")
    fun task(f: (String) -> Unit) = println("outer task")
}
class Box<T> {
    fun read(): T = error("")
    fun write(value: T) {}
    fun act(block: () -> T) = println("inner act")
    fun handle(f: Consumer<T>) = println("inner handle")
    fun task(f: suspend (T) -> Unit) = println("inner task")
}
fun <T> box(f: Box<T>.() -> Unit) = Box<T>().apply(f)
fun resultOfLambda(b: Boolean) = Outer().apply { box { if (b) read() else act { Unit } } }
fun conversions(f: (String) -> Unit) = Outer().apply { box { write("s"); handle(f); task(f) } }
fun main() {
    show("nullableLong", nullableLong(false))
    println(nullableLong(false).last().first() is Long)
    show("nullableLongOfWhen", nullableLongOfWhen(false))
    resultOfLambda(false)
    conversions { }
    show("ifElse", ifElse(false))
    show("whenElse", whenElse(false))
    show("text", text(false))
    show("ofNull", ofNull(false))
    show("ofCall", ofCall(false))
    show("branches", branches(false))
    println(lambda(false).size)
    show("ofSet", ofSet(false))
    show("threeDeep", threeDeep(false))
    show("declared", declared(false))
    show("ordinary", ordinary(false))
    show("ofUnit", ofUnit(false))
    show("before", before(false))
    show("explicit", explicit(false))
    show("expected", expected(false))
    show("swapped", swapped(false))
    show("long", long(false))
    show("open", open())
    show("lists", lists(false))
}
// CASE: an element that may be null
inline fun <reified T> show(name: String, list: List<T>) = println("$name ${T::class.simpleName} ${null is T} $list")
fun asserted(b: Boolean) = buildList { if (b) removeAt(0)!! else Unit }
fun assertedBeforeNull(b: Boolean) = buildList { if (b) removeAt(0)!! else add(null) }
fun smartCast() = buildList { add(null); val x = removeAt(0); if (x == null) 3 else x }
fun smartCastBefore(b: Boolean) = buildList { val x = if (b) removeAt(0) else null; if (x != null) x else add(42) }
fun next(b: Boolean) = buildList { if (b) iterator().next() else Unit }
fun main() {
    show("asserted", asserted(false))
    show("assertedBeforeNull", assertedBeforeNull(false))
    show("smartCast", smartCast())
    show("smartCastBefore", smartCastBefore(false))
    show("next", next(false))
}
// CASE: an element that is a Unit
fun <T> onList(f: MutableList<T>.() -> Unit): List<T> {
    val list = ArrayList<T>()
    @Suppress("UNCHECKED_CAST")
    for (n in 1..3) list.add(n as T)
    try {
        list.f()
    } catch (e: ClassCastException) {
        print("ClassCastException ")
    }
    return list
}
inline fun <reified T> show(name: String, f: (Boolean) -> List<T>) { for (b in listOf(true, false)) println("$name $b ${T::class.simpleName} ${null is T} ${f(b)}") }
fun number(b: Boolean) = onList { if (b) removeAt(0) else 3 }
fun text(b: Boolean) = onList { if (b) removeAt(0) else "s" }
fun nothing(b: Boolean) = onList { if (b) removeAt(0) else null }
fun unit(b: Boolean) = onList { if (b) removeAt(0) else Unit }
fun printed(b: Boolean) = onList { when { b -> removeAt(0); else -> print("") } }
fun whenText(b: Boolean) = onList { when { b -> removeAt(0); else -> "s" } }
fun swapped(b: Boolean) = onList { if (!b) 3 else removeAt(0) }
fun alone(b: Boolean) = onList { if (b) removeAt(0) }
fun withArgument(b: Boolean) = onList { when { b -> set(0, last()); else -> "s" } }
fun argument(b: Boolean) = onList { if (b) removeAt(0) else println(removeAt(0)) }
fun main() {
    show("argument") { argument(it) }
    show("number") { number(it) }
    show("text") { text(it) }
    show("nothing") { nothing(it) }
    show("unit") { unit(it) }
    show("printed") { printed(it) }
    show("whenText") { whenText(it) }
    show("swapped") { swapped(it) }
    show("alone") { alone(it) }
    show("withArgument") { withArgument(it) }
}
// CASE: runtime cast on a removed element of an ordinary list
fun <T> onList(f: MutableList<T>.() -> Unit): String {
    val list = ArrayList<T>()
    @Suppress("UNCHECKED_CAST")
    for (n in 1..4) list.add(n as T)
    val outcome = try {
        list.f()
        "completed"
    } catch (e: ClassCastException) {
        "ClassCastException"
    }
    return "$outcome $list"
}
fun last(b: Boolean) = onList { val i: Int = removeAt(0); if (b) removeLast() else "s" }
fun at(b: Boolean) = onList { val i: Int = removeAt(0); if (b) removeAt(2) else "s" }
fun main() {
    for (b in listOf(true, false)) println("$b ${last(b)} ${at(b)}")
}
