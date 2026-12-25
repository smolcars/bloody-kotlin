// A local variable of a function type comes before every receiver's member,
// but not one that takes that receiver.
open class O { fun on(a: String) = "member"; fun String.ex() = "memberext"
 fun a(on: (String) -> String) = run { on("a") }
 fun b(on: (String) -> String) = this.run { on("a") }
 fun c(on: (String) -> String) = runCatching { on("a") }.getOrNull()
 fun d(on: (String) -> String) = with("") { on("a") }
 fun e(on: (String) -> String) = let { on("a") }
 fun f(on: (String) -> String) = apply { println(on("a")) }.let { 1 }
 fun g(on: (String) -> String): String { val l = { on("a") }; return l() }
 fun h(on: (String) -> String): String { val l: O.() -> String = { on("a") }; return l() }
 fun i(ex: String.() -> String) = run { "".ex() }
 fun j(on: String) = run { on("a") }
}
fun main() { val o = O(); println(o.a { "param" }); println(o.b { "param" }); println(o.c { "param" }); println(o.d { "param" }); println(o.e { "param" }); o.f { "param" }; println(o.g { "param" }); println(o.h { "param" }); println(o.i { "param" }); println(o.j("")) }
