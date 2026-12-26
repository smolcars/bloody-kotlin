// REJECT: reified type parameter
// Nothing says which enum it is: its bound's own Enum<*> has no values.
inline fun <reified X : Enum<X>> find(name: String): X? = enumValues<X>().firstOrNull { it.name == name }

fun main() {
    println(find("B"))
}
