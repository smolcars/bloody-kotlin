// A `var` that is declared with a smart cast value: the type of that cast has the read-only member that is meant, and that of a later cast hides the setter
// of an extension.
// CASE: of a built-in type
// REJECT: unresolved reference: length
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var Comparable<*>.length: Int get() = 2; set(v) { println("hidden") }
var Any.length: Int get() = 3; set(v) { println("any") }
fun f(a: Any?) {
    if (a is String?) {
        var t: Any? = a
        if (t is Comparable<*>) t.length = 1
    }
}
fun main() { f("s") }
// CASE: of a class that inherits a getter from Java
// REJECT: unresolved reference: name
class F : java.io.File("f")
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var Comparable<*>.name: String get() = "2"; set(v) { println("hidden") }
var Any.name: String get() = "3"; set(v) { println("any") }
fun f(a: Any) {
    if (a is F) {
        var t: Any = a
        if (t is Comparable<*>) t.name = "1"
    }
}
fun main() { f(F()) }
// CASE: of the bound of a reified type parameter
// REJECT: unresolved reference: length
@set:Deprecated("", level = DeprecationLevel.HIDDEN) var Comparable<*>.length: Int get() = 2; set(v) { println("hidden") }
var Any.length: Int get() = 3; set(v) { println("any") }
inline fun <reified T: String> f(a: Any?) {
    if (a is T?) {
        var t: Any? = a
        if (t is Comparable<*>) t.length = 1
    }
}
fun main() { f<String>("abc") }
