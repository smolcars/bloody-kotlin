// PLUGIN: serialization
import kotlinx.serialization.*
@Serializable data class P(val a: Int)
fun main() { println(l.plain<P>("{\"a\":1}")); println(l.enc(P(1))); println(l.dec<P>("{\"a\":2}")) }
// FILE: lib/Lib.kt
package l
import kotlinx.serialization.*
import kotlinx.serialization.json.Json
val json = Json { ignoreUnknownKeys = true }
class R { fun raise(s: String): Nothing = throw RuntimeException(s) }
inline fun <A> either(b: R.() -> A): A = try { R().b() } catch (e: RuntimeException) { throw e }
inline fun <reified T> plain(i: String): T = json.decodeFromString<T>(i)
inline fun <reified T> dec(i: String): T = either { try { json.decodeFromString<T>(i) } catch (e: SerializationException) { raise("b") } }
inline fun <reified T> enc(i: T): String = either { try { json.encodeToString(i) } catch (e: SerializationException) { raise("b") } }
