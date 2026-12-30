// Objects whose signatures name a reified type parameter, through the inline functions of two libraries.
// FILE: base/One.kt
import java.lang.reflect.ParameterizedType
abstract class Ref<T> { val type get() = (javaClass.genericSuperclass as ParameterizedType).actualTypeArguments[0].toString() }
inline fun <reified T> direct(): String = object : Ref<T>() {}.type
inline fun <reified T> list(): String = object : Ref<List<T>>() {}.type
inline fun <reified T> both(): String = object : Ref<T>() { val name = T::class.java.simpleName }.let { it.type + "/" + it.name }
inline fun <A, reified B> second(a: A): String = object : Ref<B>() {}.type
inline fun <T> plain(): String = object : Ref<T>() {}.type
inline fun <reified T> nested(): String = object : Ref<Int>() { val inner = object : Ref<T>() {}.type }.inner
inline fun <reified T> called(crossinline f: () -> String): String = object : Ref<T>() { fun g() = f() }.let { it.type + it.g() }
inline fun <reified T> calledOperation(crossinline f: () -> String): String = object : Ref<Int>() { fun g() = f() + T::class.java.simpleName }.g()
inline fun <reified T> members(): String = object { @JvmField val x: List<T>? = null; fun m(a: T): T? = a; fun <T> own(a: T): T? = a }.javaClass.let { c ->
    c.getField("x").genericType.toString() + c.declaredMethods.filter { it.name == "m" || it.name == "own" }.sortedBy { it.name }.map { it.genericReturnType.toString() } }
inline fun <reified T> calledMembers(crossinline f: () -> Unit): String = object { fun m(a: T): T? { f(); return a } }.javaClass.let { c ->
    c.declaredMethods.filter { it.name == "m" }.map { it.genericReturnType.toString() }.toString() }
inline fun <reified T> inLambda(): String = listOf(1).map { object : Ref<T>() {}.type }.toString()
inline fun <reified T> inStored(): String { val f = { object : Ref<T>() {}.type }; return f() }
inline fun <reified T> methodShadow(): String = object {
    fun <T> own(): String = object : Ref<T>() {}.type
    fun outer(): String = object : Ref<T>() {}.type
}.let { it.own<String>() + "/" + it.outer() }
// FILE: lib/Two.kt
inline fun <reified T> same() = direct<T>()
inline fun <reified K> renamed() = direct<K>()
inline fun <reified K> renamedList() = list<K>()
inline fun <reified K> renamedBoth() = both<K>()
inline fun <reified T> inList() = direct<List<T>>()
inline fun <reified T> inArray() = direct<Array<T>>()
inline fun <reified A, reified B> swapped() = second<B, A>(null as B)
inline fun <reified T> notReified() = plain<T>()
inline fun <reified K> renamedNested() = nested<K>()
inline fun <reified K> withLambda(s: String) = called<K> { s }
inline fun <reified T> twice() = direct<T>() + " " + object : Ref<T>() {}.type
inline fun <reified T> nullable() = direct<T?>()
inline fun <reified T> known() = direct<Set<Int>>() + T::class.java.simpleName
fun <T> ordinary() = runCatching { direct<Map<Int, List<String>>>() }.getOrNull()
class Del(val s: String) { inline operator fun <R, reified T> getValue(r: R, p: kotlin.reflect.KProperty<*>): T = (s + direct<T>()) as T }
inline fun <reified K> withOperation(s: String) = calledOperation<K> { s }
inline fun <reified K> withMembers() = members<K>()
inline fun <reified K> withCalledMembers() = calledMembers<K> { }
inline fun <reified K> crossed(crossinline f: () -> String) = called<K> { f() }
inline fun <reified K> withLambdas() = inLambda<K>() + inStored<K>()
inline fun <reified K> stored(): String { val f = { renamed<K>() + called<K> { "!" } }; return f() }
inline fun <reified K> kept(): String = object { val s = direct<K>() }.s
inline fun <K> bothPlain() = plain<K>()
fun localOrdinary() = renamed<List<String>>()
fun localNotReified() = notReified<Int>()
private inline fun <reified K> privCalled(s: String) = called<K> { s }
fun localPrivCalled(s: String) = privCalled<List<Int>>(s)
inline fun <reified K> wrapMethodShadow() = methodShadow<K>()
// FILE: Main.kt
inline fun <reified X> again() = renamed<X>()
val d: Comparable<String> by Del("d ")
fun main() {
    fun t(n: String, f: () -> String?) = println(n + ": " + runCatching(f))
    t("same") { same<List<Int>>() }; t("renamed") { renamed<List<Int>>() }; t("renamedList") { renamedList<List<Int>>() }
    t("renamedBoth") { renamedBoth<List<Int>>() }; t("inList") { inList<String>() }; t("inArray") { inArray<String>() }
    t("swapped") { swapped<List<Int>, String?>() }; t("notReified") { notReified<Int>() }; t("renamedNested") { renamedNested<List<Int>>() }
    t("withLambda") { withLambda<List<Int>>("!") }; t("twice") { twice<List<Int>>() }; t("nullable") { nullable<List<Int>>() }
    t("known") { known<String>() }; t("ordinary") { ordinary<Int>() }; t("again") { again<List<Int>>() }; t("d") { d.toString() }
    t("withOperation") { withOperation<List<Int>>("!") }; t("withMembers") { withMembers<List<Int>>() }; t("withCalledMembers") { withCalledMembers<List<Int>>() }
    t("crossed") { crossed<List<Int>> { "?" } }; t("withLambdas") { withLambdas<List<Int>>() }; t("stored") { stored<List<Int>>() }; t("kept") { kept<List<Int>>() }
    t("bothPlain") { bothPlain<List<Int>>() }; t("localOrdinary") { localOrdinary() }; t("localNotReified") { localNotReified() }
    t("localPrivCalled") { localPrivCalled("!") }; t("wrapMethodShadow") { wrapMethodShadow<List<Int>>() }
}
