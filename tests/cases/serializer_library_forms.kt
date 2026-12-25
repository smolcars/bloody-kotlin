// PLUGIN: serialization
import kotlinx.serialization.*
import kotlinx.serialization.modules.*
import l.*
@Serializable data class P(val a: Int)
@Serializable data class B<T>(val v: T)
@Serializable enum class K { X, Y }
interface Shape
@Serializable data class Sq(val n: Int) : Shape
fun t(f: () -> Any?) = println(try { f() } catch (e: Throwable) { e.javaClass.name + e.message?.take(60) })
inline fun <reified S> via(i: String) = dec<List<S>>(i)
fun main() {
    t { ser<P>().descriptor.serialName }; t { ser<List<P?>>().descriptor }; t { ser<B<P>>().descriptor }; t { ser<K>().descriptor.serialName }; t { ser<String?>().descriptor }; t { ser<Array<P>>().descriptor.serialName }
    t { smod<P>(SerializersModule { }).descriptor.serialName }; t { mod.serializer<P>().descriptor.serialName }
    t { via<P>("[{\"a\":1}]") }; t { via<P?>("[null]") }; t { dec<Map<String, B<Int>>>("{\"q\":{\"v\":2}}") }
    t { lam<P>()("{\"a\":4}") }; t { lam<List<B<K>>>()("[{\"v\":\"Y\"}]") }; t { obj<P>().go(P(3)) }; t { obj<List<P>>().go(listOf(P(3))) }; t { cross<P> { "{\"a\":7}" } }
    t { lam<Shape>()("{}") }
}
// FILE: lib/Lib.kt
package l
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.modules.*
val mod = SerializersModule { }
val json = Json { ignoreUnknownKeys = true }
inline fun <reified T> ser() = serializer<T>()
inline fun <reified T> smod(m: SerializersModule) = m.serializer<T>()
inline fun <reified T> dec(i: String): T = json.decodeFromString<T>(i)
inline fun <reified T> lam(): (String) -> T = { s -> json.decodeFromString<T>(s) }
interface Go<T> { fun go(t: T): String }
inline fun <reified T> obj() = object : Go<T> { val s = json.serializersModule.serializer<T>(); override fun go(t: T) = json.encodeToString(t) + s.descriptor.serialName }
inline fun <reified T> cross(crossinline f: () -> String): T { val g = { json.decodeFromString<T>(f()) }; return g() }
