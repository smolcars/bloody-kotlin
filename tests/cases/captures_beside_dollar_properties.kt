fun main() {
    val x = 3; val y = "y"
    class L { val `$x` = 4; var `$y`: Any = 5; val `$x$inlined` = 1; fun g() = "$x$y${`$x`}${`$y`}" }
    println(L().g())
    println(L::class.java.declaredFields.map { it.name }.sorted())
    val o = object { val `$x` = 4; fun g() = x + `$x` }
    println(o.javaClass.declaredFields.map { it.name }.sorted().toString() + o.g())
    val l = object { val `$x` = 4; val p by lazy { x }; fun g() = object { val `$x` = 6; fun h() = x + `$x` }.h() + p }
    println(l.g())
    println(l.javaClass.declaredFields.map { it.name }.sorted())
}
