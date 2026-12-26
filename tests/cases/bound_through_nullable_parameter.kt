// A type that only its own bound says something of is that bound where a T? of
// <T : Any> takes it, as requireNotNull's.
interface U
class V : U { override fun toString() = "V" }
class In(val m: Map<String, Any?>)
fun <B : U> In.g(k: String): B? = m[k] as B?
fun <C> In.h(k: String): C? = m[k] as C?
inline fun <reified T : java.io.Serializable> In.ext(k: String): T? = m[k] as? T
fun <N : Any> nn(t: N?): N = t!!
fun <N : CharSequence> nc(t: N?): N = t!!
fun <N : Any> nl(t: List<N?>): N? = t[0]
fun <N : Any> ls(t: () -> N?): N = t()!!
fun len(s: String?): Int { val t = requireNotNull<String>(s); return t.length + s.length }

fun main() {
    val i = In(mapOf("u" to V(), "s" to "str"))
    println(requireNotNull(i.g("u")))
    val a = checkNotNull(i.h("u")) { "no" }
    println(a)
    val s = requireNotNull(i.ext("s")) as CharSequence
    println(s.length)
    val x = nn(i.g("u"))
    val y: U = x
    println(y)
    println(nc(i.h("s")).length)
    println(nl(listOf(i.g("u"))))
    println(ls { i.g("u") })
    println(nn(nn(i.g("u"))))
    println(listOfNotNull(i.g("u")))
    println(len("abc"))
    println(requireNotNull<List<Int>>(emptyList()).size)
}
