// A boxed receiver stays the same object below an object or a context that the
// function also takes.
class C(val n: String)
@JvmInline value class V(val x: Int)
@JvmInline value class S(val x: String)
context(c: C) fun Int?.ext(): Any? = this
context(c: C) fun Long?.extL(a: Any?): String = "${this === a} ${c.n}"
context(c: C) fun Int.plain(k: Long): String = "$this $k ${c.n}"
context(c: C) fun Long.plainL(k: Long): String = "$this $k ${c.n}"
context(c: C) fun <T> T.gen(a: Any?): String = "${(this as Any?) === a} ${c.n}"
context(c: C) inline fun Int?.inl(a: Any?): String = "${(this as Any?) === a} ${c.n}"
context(c: C) inline fun Long.inlL(): String = "$this ${c.n}"
context(c: C) inline fun <T> T.inlG(a: Any?): String = "${(this as Any?) === a} ${c.n}"
context(c: C) fun V?.vext(): Any? = this
context(c: C) fun V.vplain(): Any? = this
context(c: C) fun S?.sext(): Any? = this
context(c: C) fun Unit?.unit(): String = "$this ${c.n}"
context(c: C) fun Any?.any(a: Any?): String = "${this === a} ${c.n}"
context(c: C) val Long?.pL: Any? get() = this
class R(val tag: String) {
    fun Int?.m(a: Any?): String = "${(this as Any?) === a} $tag"
    fun Long?.mL(a: Any?): String = "${(this as Any?) === a} $tag"
    fun Long.mp(k: Int): String = "$this $k $tag"
    context(c: C) fun Long?.mc(a: Any?): String = "${(this as Any?) === a} $tag ${c.n}"
    context(c: C) inline fun Long?.mi(a: Any?): String = "${(this as Any?) === a} $tag ${c.n}"
    fun <T> T.mg(a: Any?): String = "${(this as Any?) === a} $tag"
    fun V?.mv(): String = "$this $tag"
    var Int?.w: Any?; get() = this; set(v) { println("${(this as Any?) === v} $tag") }
    fun go(x: Int?, l: Long?, v: V?, s: S?, u: Unit?, n: Int?) {
        println(x?.m(x)); println(l?.mL(l)); println(l?.mp(2)); println(x?.mg(x)); println(l?.mg(l)); println(v?.mv()); x?.w = x; println(x?.w === x)
        println(n?.m(n)); n?.w = 1
        with(C("c")) {
            println(x?.ext() === x); println(l?.extL(l)); println(x?.plain(3L)); println(l?.plainL(4L)); println(x?.gen(x)); println(l?.gen(l))
            println(x?.inl(x)); println(l?.inlL()); println(l?.inlG(l)); println(v?.vext()); println(v?.vplain()); println(s?.sext()); println(u?.unit()); println(l?.any(l)); println(l?.pL === l)
            println(l?.mc(l)); println(l?.mi(l)); println(n?.ext()); println(n?.inl(n))
            context(c: C) fun Long?.loc(a: Any?): String = "${(this as Any?) === a} ${c.n}"
            fun Int?.loc2(a: Any?): String = "${(this as Any?) === a}"
            context(c: C) fun Int.loc3(a: Long): String = "$this $a ${c.n}"
            println(l?.loc(l)); println(x?.loc2(x)); println(x?.loc3(5L))
        }
    }
}
fun main() { R("t").go(1000, 1000L, V(1000), S("s"), Unit, null) }
