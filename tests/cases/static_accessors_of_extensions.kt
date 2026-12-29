// CASE: by the annotation of an accessor
class Outer {
    companion object {
        var String.a: Int
            @JvmStatic get() = 5
            @JvmStatic set(value) { println(value) }
        @get:JvmStatic val String.b: Int get() = 6
        @JvmStatic val String.c: Int get() = 7
        var String.d: Int
            get() = 8
            @JvmStatic set(value) { println(value) }
    }
}
object Single {
    var String.a: Int
        @JvmStatic get() = 5
        @JvmStatic set(value) { println(value) }
    @get:JvmStatic val String.b: Int get() = 6
    var String.d: Int
        get() = 8
        @JvmStatic set(value) { println(value) }
    fun own() { "".a = 3; "".a += 1; println("".a + "".b + "".d) }
}
fun main() {
    for (c in listOf(Outer::class.java, Outer.Companion::class.java, Single::class.java)) println(c.declaredMethods.map { it.toString() }.sorted().joinToString("\n"))
    with(Outer) { "".a = 1; println("".a + "".b + "".c); "".d = 2; "".d += 1 }
    with(Single) { "".a = 1; println("".a + "".b); "".d = 2; "".d += 1; "".a++ }
    Single.own()
}
