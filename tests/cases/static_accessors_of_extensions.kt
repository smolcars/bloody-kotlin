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
// CASE: of which the other one isn't static
object A { @get:JvmStatic var String.a: Int
    get() = 1
    set(v) { println("A" + v) } }
object D { var String.d: Int
    get() = 8
    @JvmStatic set(v) { println("D" + v) } }
class C { companion object {
    @get:JvmStatic var String.c: Int
        get() = 1
        set(v) { println("C" + v) }
    var String.e: Int
        get() = 5
        @JvmStatic set(v) { println("E" + v) } }
    fun f() { "".c = 2; "".c += 3; "".c++; for (i in 1..3) "".e = i; "".e += 2; "".e++; println("".c++ + "".e-- + ++"".c + --"".e) }
}
fun main() {
    with(A) { "".a = 2; "".a += 4; "".a++; println("".a++); println(++"".a) }
    with(D) { for (i in 1..3) "".d = i; for (i in 1..3) "".d += i; for (i in 1..2) "".d++; println("".d++); println(--"".d) }
    C().f()
}
// CASE: with wide values and receivers
object R { @get:JvmStatic inline var <reified T> List<T>.r: String
    get() = T::class.java.simpleName
    set(v) { println(v + T::class.java.simpleName) }
  @set:JvmStatic var Long.w: Long
    get() = 2L
    set(v) { println("w$this$v") }
  @get:JvmStatic var Long.x: Long
    get() = 2L
    set(v) { println("x$this$v") }
  @set:JvmStatic var Long.y: String
    get() = "y"
    set(v) { println("y$this$v") }
  @get:JvmStatic var Int.z: Double
    get() = 1.5
    set(v) { println("z$this$v") } 
  @get:JvmStatic var p: Long
    get() = 1L
    set(v) { println("p$v") } }
fun main() { with(R) { listOf(1).r = "a"; listOf(1).r += "b"; for (i in 1L..2L) { i.w = 4; i.w += 5L; i.w++; println(i.w++); println(--i.w); i.x = 4; i.x += 5L; i.x++; println(i.x++); println(--i.x)
  i.y = "k"; i.y += "l"; 3.z = 2.5; 3.z += 1.0; println(3.z++); println(++3.z) } }
  R.p += 2L; println(R.p++); println(++R.p) }
