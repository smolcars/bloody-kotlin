class Prop(val n: String)
class T(val tag: String) {
    fun Prop.plain(): String = build(n)
    val Prop.p: String get() = build(n)
    val Prop.r: String get() = tagged
    fun Prop.lam(): String = run { build(n) }
    fun Prop.lam2(): () -> String = { build(n) }
    fun Prop.inWith(): String = with(3) { build(n + this) }
    context(s: StringBuilder) fun Prop.two(): String = build(n) + s
    fun Prop.obj(): String { val o = object { fun f() = build(n) }; return o.f() }
    fun Prop.local(): String { fun g(): String { return build(n) }; return g() }
    inner class In { fun Prop.i(): String = build(n) + tagged; fun go() = Prop("i").i() }
    fun Prop.self(): String = selfie()
    fun go() = listOf(Prop("a").plain(), Prop("b").p, Prop("c").r, Prop("d").lam(), Prop("e").lam2()(), Prop("f").inWith(), with(StringBuilder("sb")) { Prop("g").two() }, Prop("h").obj(), Prop("j").local(), In().go(), Prop("k").self())
}
class U(val tag: String) { fun T.other(): String = build("u"); fun go() = T("inner").other() }
object O : I { fun Prop.x() = need(n); fun go() = Prop("o").x() }
interface I
context(t: T) fun build(x: String): String = t.tag + x
context(t: T) val tagged: String get() = t.tag + "!"
context(p: Prop) fun selfie(): String = p.n
context(i: I) fun need(x: String) = x + (i === O)
fun main() { println(T("t:").go()); println(U("u").go()); println(O.go()) }
