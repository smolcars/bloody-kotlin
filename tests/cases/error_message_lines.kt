// An exception of error() is on the line of its call if the message has a try or a branch, or calls one
// of the program's own inline functions where a constant condition doesn't leave it out.
fun t1(): Nothing {
    error(
        "a" + try { "yes" }
        catch (e: Exception) {
            "no"
        }
    )
}
fun t2(s: String): Nothing {
    error(
        if (s == "") try { "yes" }
        catch (e: Exception) {
            "no"
        } else
            "x"
    )
}
fun t3(): Nothing {
    error(
        run {
            try { "yes" }
            catch (e: Exception) {
                "no"
            } }
    )
}
fun t4(s: String): Nothing = error(
    s.reversed()
)
inline fun same(s: String) = s
fun t5(s: String): Nothing = error(
    same(s)
)
const val DEBUG = false
inline fun empty(s: String) = s.isEmpty()
class Holder(var store: String) {
    var read: String
        inline get() = store
        set(value) { store = value }
    var written: String
        get() = store
        inline set(value) { store = value }
    fun t6(b: Boolean): Nothing = error(
        if (b) { read = "a"; store.uppercase() } else "no")
    fun t7(b: Boolean): Nothing = error(
        if (b) { written = "b"; store.uppercase() } else "no")
}
fun t8(h: Holder, b: Boolean): Nothing = error(
    if (b) { h.read = "c"; h.store.uppercase() } else "no")
fun t9(h: Holder, b: Boolean): Nothing = error(
    if (b) { h.written = "d"; h.store.uppercase() } else "no")
fun t10(h: Holder, b: Boolean): Nothing = error(
    if (b) { h.read += "e"; h.store.uppercase() } else "no")
fun t11(s: String): Nothing = error(
    if (DEBUG) same(s) else s.uppercase())
fun t12(s: String): Nothing = error(
    if (!DEBUG) s.uppercase() else same(s))
fun t13(s: String): Nothing = error(
    if (DEBUG && empty(s)) "no" else s.uppercase())
fun t14(s: String): Nothing = error(
    when { DEBUG -> same(s); s == "" -> "no"; else -> s.uppercase() })
fun t15(s: String): Nothing = error(
    when { true -> s.uppercase(); empty(s) -> "no"; else -> same(s) })
class Bag { operator fun plusAssign(i: Int) { print("plus ") } }
class Kept(val bag: Bag) {
    operator fun getValue(o: Any?, p: Any?) = bag
    inline operator fun setValue(o: Any?, p: Any?, v: Bag) { try { print("set ") } finally { print("finally ") } }
}
class Loaded(val s: String) { companion object { init { print("init ") } } }
fun load(kept: Kept, b: Boolean) {
    var bag by kept
    Loaded(if (b) { bag += 1; "ok" } else "no")
}
fun t16(kept: Kept, b: Boolean) {
    var bag by kept
    error(
        if (b) { bag += 1; "ok".uppercase() } else "no")
}
fun main() {
    val h = Holder("")
    val kept = Kept(Bag())
    load(kept, true)
    for (f in listOf<() -> Any>({ t1() }, { t2("") }, { t2("x") }, { t3() }, { t4("cba") }, { t5("own") }, { h.t6(true) }, { h.t7(true) }, { t8(h, true) }, { t9(h, true) }, { t10(h, true) },
        { t11("f") }, { t12("g") }, { t13("h") }, { t14("i") }, { t15("j") }, { t16(kept, true) }))
        println(try { f() } catch (e: Throwable) { "${e.message} ${e.stackTrace.first { it.methodName[0] == 't' }.lineNumber}" })
}
