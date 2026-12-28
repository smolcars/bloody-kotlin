// CASE: repeated
// NAMES:
fun g(): String = ""
fun f() {
    val _ = g()
    val _ = g()
    val _: Any = g()
    val x = 1
    val _ = x
}
// CASE: implicit ignorable type
// NAMES:
typealias U = Unit
fun unit() {}
fun alias(): U {}
fun nullable(): Unit? = null
fun f() {
    val _ = Unit
    val _ = unit()
    val _ = alias()
    val _ = nullable()
    val _: Unit = unit()
    val _ = java.lang.Void::class
    for (_ in arrayOf(Unit)) {}
    for (_: Unit in arrayOf(Unit)) {}
    when (val _ = unit()) { Unit -> {} }
    when (val _: Unit = unit()) { Unit -> {} }
    listOf(Unit).forEach { _ -> }
    val (_, _) = Pair(Unit, Unit)
}
// CASE: a mutable collection's members are Kotlin's, not platform types
// NAMES:
fun f(l: MutableList<String>, m: MutableMap<String, Int>) {
    val s = l.get(0)
    println(s as String)
    val t = l[0]
    println(t as String)
    println(buildList { add(""); val e = get(0); println(e as String) })
    val i = l.iterator()
    i.remove()
    println(m.get("") as Int?)
}
// CASE: local visibility
// NAMES: -Wextra
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun f() {
    public var a = 0
    private var b = 0
    internal val c = 0
    a = b + c
}
