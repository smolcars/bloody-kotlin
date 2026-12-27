fun name(x: Any) = x::class.java.name

fun main() {
    println(Enum.Companion::class.java.name)
    println(name(Enum.Companion))
    println(name(Enum))
    println(listOf<Any>(Boolean.Companion, Byte.Companion, Char.Companion, Double.Companion, Float.Companion,
        Int.Companion, Long.Companion, Short.Companion, String.Companion).map(::name))
    println(Enum.Companion === Enum)
}
