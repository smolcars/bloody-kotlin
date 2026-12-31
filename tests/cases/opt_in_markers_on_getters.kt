// An opt-in marker on a getter is an error, and doesn't count for reads where that error is suppressed.
// CASE: a read of an extension
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
@get:E var String.p: Int get() = 1; set(v) { println(v) }
fun main() { println("".p) }
// CASE: references to an extension
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
@get:E var String.p: Int get() = 1; set(v) { println(v) }
fun main() { println(""::p.get()); println(String::p.get("")) }
// CASE: a write of an extension
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
@get:E var String.p: Int get() = 1; set(v) { println(v) }
fun main() { "".p = 1 }
// CASE: an update of an extension
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
@get:E var String.p: Int get() = 1; set(v) { println(v) }
fun main() { "".p += 1 }
// CASE: a member extension
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
class C { @get:E var String.p: Int get() = 1; set(v) { println(v) } }
fun main() { with(C()) { println("".p) } }
// CASE: a read of one with a marker on its setter
@file:Suppress("OPT_IN_MARKER_ON_WRONG_TARGET")
@RequiresOptIn annotation class E
@set:E var String.p: Int get() = 1; set(v) { println(v) }
fun main() { println("".p) }
