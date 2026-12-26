// The Java methods that Kotlin sees as properties of another name form, an enum's
// name() or a HashMap's entrySet(), and those it hides, getDeclaringClass(), are no
// members to call: name() in an enum is a function of the file.
import java.util.concurrent.TimeUnit
fun name() = "top name"
fun ordinal() = "top ordinal"
fun getDeclaringClass() = "top class"
fun entrySet() = "top entrySet"
fun keySet() = "top keySet"
fun values() = "top values"
fun size() = "top size"
fun length() = "top length"
fun isEmpty() = "top isEmpty"
enum class E { A, B { override fun f() = "b " + name() + name }; open fun f() = name() + ordinal() + getDeclaringClass() + name + ordinal; fun g() = this.run { name() + ordinal() }; companion object { fun h() = name() } }
class M : HashMap<String, Int>() { fun f() = listOf(entrySet(), keySet(), values(), size(), entries, keys, size) + values.size }
class L : ArrayList<Int>() { fun f() = listOf(size(), size) }
class LM : java.util.LinkedHashMap<String, Int>() { override val entries get() = super.entries; override val keys get() = super.keys; override val values get() = super.values; override val size get() = super.size
    fun f() = listOf(entrySet(), keySet(), values(), size(), entries, keys, size) }
class CS(val s: String) : CharSequence { override val length = s.length; override fun get(index: Int) = s[index]; override fun subSequence(startIndex: Int, endIndex: Int) = this; fun f() = length() + length }
fun ext(e: E) = with(e) { name() + ordinal() + name + ordinal }
fun ext2(e: TimeUnit) = with(e) { name() + ordinal() + name + ordinal + getDeclaringClass() }
fun ext3(m: HashMap<String, Int>) = with(m) { entrySet() + keySet() + values() + size() + entries + keys + values + size }
fun ext4(m: StringBuilder) = m.run { length() + length }
fun Enum<*>.x() = name() + ordinal() + name + ordinal
enum class F { A; fun f() = super.getDeclaringClass().name }
class G { fun getDeclaringClass() = "own"; val x = getDeclaringClass() }
fun main() {
    println(F.A.f() + G().x)
    println(E.A.f()); println(E.B.f()); println(E.A.g()); println(E.h()); println(M().f()); println(L().f()); println(LM().f()); println(CS("abc").f())
    println(ext(E.A)); println(ext2(TimeUnit.DAYS)); println(ext3(hashMapOf("a" to 1))); println(ext4(StringBuilder("ab"))); println(E.B.x())
    println(E.A.name + E.A.ordinal + E.valueOf("A") + E.values().size + E.A.declaringJavaClass); println(E.A::name.get()); println(E::ordinal.get(E.B)); println(E.A::name.name)
    val h = hashMapOf("a" to 1); println(h.entries.first().key + h.keys + h.values + h.size); val s = java.util.TreeMap<String, Int>(h); println(s.entries.toString() + s.keys + s.values + s.size); println(java.util.concurrent.ConcurrentHashMap(h).keys.toList())
    println(java.util.concurrent.ConcurrentHashMap(h).let { it.entries.size + it.values.size }); println(java.util.Properties().keys); val r = h::entries; println(r.get()); println(java.util.EnumMap<E, Int>(E::class.java).keys)
}
