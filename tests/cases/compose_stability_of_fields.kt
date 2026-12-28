// PLUGIN: compose
// The type parameter of the value class isn't one of the class that holds it, and one class holds another again and again.
@JvmInline value class Id<T>(val raw: T)
class Holder(val id: Id<Int>)
class HolderOfEnum(val e: Enum<*>)
class A0(val x: Int); class A1(val x: A0); class A2(val x: A1); class A3(val x: A2, val again: A1)
class B0(var x: Int); class B1(val x: B0); class B2(val x: B1, val again: A3)
fun main() {
    for (c in listOf(Holder::class, HolderOfEnum::class, A3::class, B1::class, B2::class)) println(c.simpleName + " " + c.java.getDeclaredField("\$stable").get(null))
}
