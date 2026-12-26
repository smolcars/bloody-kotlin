// An enum's name and ordinal on a type whose first bound is an interface.
interface Tag { val tag: String get() = "tag" }
enum class E(val value: String) : Tag { A("x"), B("y") }
val name = "top"

inline fun <reified T> names(): List<String> where T : Tag, T : Enum<T> = enumValues<T>().map { it.name }
fun <T> read(x: T): String where T : Tag, T : Enum<T> = x.name + x.ordinal + x.tag
fun <T> T.implicit(): String where T : Tag, T : Enum<T> = name + ordinal + run { name }
fun <T> refs(x: T): List<Any> where T : Tag, T : Enum<T> = listOf(x::name.get(), (x::ordinal)())
fun <T> comparable(x: T): String where T : Comparable<T>, T : Enum<T> = x.name
fun <T> tagOnly(x: T): String where T : Tag, T : Comparable<T> = name + x.tag
fun cast(x: Any): String = if (x is Tag && x is Enum<*>) x.name + x.ordinal else name
class Box<T>(val x: T) where T : Tag, T : Enum<T> { val name = x.name; fun ordinal() = x.ordinal }

fun main() {
    println(names<E>())
    println(read(E.B) + " " + E.B.implicit() + " " + refs(E.A) + " " + comparable(E.A) + " " + tagOnly(E.A))
    println(cast(E.B) + " " + cast(1) + " " + Box(E.B).name + Box(E.B).ordinal())
}
