// kotlinc sees what a Java collection has for its type parameters in one of three ways: as Kotlin's collection does, with a primitive in its box, or as an `E!`,
// which is in its box and may be null. The names and bridges of the members that a class inherits or overrides depend on it.
// FILE: lib/Lib.kt
package l
import java.util.*
import java.util.concurrent.*
@JvmInline value class N(val s: String) : Comparable<N> { override fun compareTo(other: N) = s.compareTo(other.s) }
open class VI : Vector<Int>()
open class VU : Vector<UInt>()
open class VN : Vector<N>()
open class WI : CopyOnWriteArrayList<Int>()
open class WU : CopyOnWriteArrayList<UInt>()
open class WN : CopyOnWriteArrayList<N>()
open class LI : ArrayList<Int>()
open class LU : ArrayList<UInt>()
open class LN : ArrayList<N>()
open class DI : java.util.ArrayDeque<Int>()
open class DU : java.util.ArrayDeque<UInt>()
open class DN : java.util.ArrayDeque<N>()
open class SI : HashSet<Int>()
open class SU : HashSet<UInt>()
open class SN : HashSet<N>()
open class HI : LinkedHashSet<Int>()
open class HU : LinkedHashSet<UInt>()
open class HN : LinkedHashSet<N>()
open class MI : HashMap<Int, Int>()
open class MU : HashMap<UInt, UInt>()
open class MN : HashMap<N, N>()
open class KI : LinkedHashMap<Int, Int>()
open class KU : LinkedHashMap<UInt, UInt>()
open class KN : LinkedHashMap<N, N>()
open class TI : TreeMap<Int, Int>()
open class TU : TreeMap<UInt, UInt>()
open class TN : TreeMap<N, N>()
open class CI : ConcurrentHashMap<Int, Int>()
open class CU : ConcurrentHashMap<UInt, UInt>()
open class CN : ConcurrentHashMap<N, N>()
open class JI : ConcurrentSkipListMap<Int, Int>()
open class JU : ConcurrentSkipListMap<UInt, UInt>()
open class JN : ConcurrentSkipListMap<N, N>()
open class BI : Hashtable<Int, Int>()
open class BU : Hashtable<UInt, UInt>()
open class BN : Hashtable<N, N>()
open class RemovesU : ArrayList<UInt>() { override fun remove(element: UInt) = super.remove(element) }
open class RemovesI : ArrayList<Int>() { override fun remove(element: Int) = super.remove(element) }
open class TX : TreeMap<Int, UInt>()
// FILE: lib/J.java
package l;
import java.util.*;
public class J<K, V> extends HashMap<K, V> { @Override public final HashSet<K> keySet() { return new HashSet<>(super.keySet()); } }
// FILE: Main.kt
import java.util.*
import java.util.concurrent.*
import l.*
var log = ""
fun t(n: String, f: () -> Any?) { log = ""; val r = try { f() } catch (e: Throwable) { e.javaClass.simpleName }; println("$n $r $log") }
@Suppress("UNCHECKED_CAST")
fun <T> nulls(n: String, x: MutableCollection<T>, v: T) { val y = x as MutableCollection<T?>
  t(n) { y.add(null); y.add(v); y.size }; t("contains") { "${y.contains(null)} ${y.contains(v)} ${(y as Collection<Any?>).contains(1L)}" }; t("remove") { "${y.remove(null)} ${y.remove(v)}" }
  if (y is List<*>) t("indexOf") { y.add(null); y.add(v); val z = y as MutableList<T?>; "${z.indexOf(null)} ${z.lastIndexOf(null)} ${z.indexOf(v)} ${z.removeAt(0)}" } }
@Suppress("UNCHECKED_CAST")
fun <T> nulls(n: String, x: MutableMap<T, T>, v: T) { val y = x as MutableMap<T?, T?>
  t(n) { y[v] = v; y[null] = null; y.size }; t("contains") { "${y.containsKey(null)} ${y.containsValue(null)} ${y.containsKey(v)} ${y.containsValue(v)}" }
  t("get") { "${y[null]} ${y[v]} ${y.getOrDefault(null, v)}" }; t("remove") { "${y.remove(null, null)} ${y.remove(null)} ${y.remove(v, v)} ${y.size}" } }
fun lists(x: Class<*>) = println(x.simpleName + x.declaredMethods.map { "${it.name}(${it.parameterTypes.joinToString { it.simpleName }})${it.returnType.simpleName}" }.filter { !it.startsWith("remove-") }.sorted())
class OVU : Vector<UInt>() {
  override fun contains(element: UInt): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: UInt): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: UInt): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): UInt { log += "a"; return super.removeAt(index) }
}
class OWN : CopyOnWriteArrayList<N>() {
  override fun contains(element: N): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: N): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: N): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): N { log += "a"; return super.removeAt(index) }
}
class OLI : ArrayList<Int>() {
  override fun contains(element: Int): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: Int): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: Int): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): Int { log += "a"; return super.removeAt(index) }
}
class OLU : ArrayList<UInt>() {
  override fun contains(element: UInt): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: UInt): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: UInt): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): UInt { log += "a"; return super.removeAt(index) }
}
class PVU : VU() {
  override fun contains(element: UInt): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: UInt): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: UInt): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): UInt { log += "a"; return super.removeAt(index) }
}
class PVN : VN() {
  override fun contains(element: N): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: N): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: N): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): N { log += "a"; return super.removeAt(index) }
}
class PWN : WN() {
  override fun contains(element: N): Boolean { log += "c"; return super.contains(element) }
  override fun remove(element: N): Boolean { log += "r"; return super.remove(element) }
  override fun indexOf(element: N): Int { log += "i"; return super.indexOf(element) }
  override fun removeAt(index: Int): N { log += "a"; return super.removeAt(index) }
}
class OMI : HashMap<Int, Int>() {
  override fun containsKey(key: Int): Boolean { log += "k"; return super.containsKey(key) }
  override fun containsValue(value: Int): Boolean { log += "v"; return super.containsValue(value) }
  override fun get(key: Int): Int? { log += "g"; return super.get(key) }
  override fun remove(key: Int): Int? { log += "r"; return super.remove(key) }
  override fun remove(key: Int, value: Int): Boolean { log += "R"; return super.remove(key, value) }
  override fun getOrDefault(key: Int, defaultValue: Int): Int { log += "d"; return super.getOrDefault(key, defaultValue) }
}
class OTU : TreeMap<Int, UInt>() {
  override fun containsKey(key: Int): Boolean { log += "k"; return super.containsKey(key) }
  override fun containsValue(value: UInt): Boolean { log += "v"; return super.containsValue(value) }
  override fun get(key: Int): UInt? { log += "g"; return super.get(key) }
  override fun remove(key: Int): UInt? { log += "r"; return super.remove(key) }
  override fun remove(key: Int, value: UInt): Boolean { log += "R"; return super.remove(key, value) }
  override fun getOrDefault(key: Int, defaultValue: UInt): UInt { log += "d"; return super.getOrDefault(key, defaultValue) }
}
class OBU : Hashtable<UInt, UInt>() {
  override fun containsKey(key: UInt): Boolean { log += "k"; return super.containsKey(key) }
  override fun containsValue(value: UInt): Boolean { log += "v"; return super.containsValue(value) }
  override fun get(key: UInt): UInt? { log += "g"; return super.get(key) }
  override fun remove(key: UInt): UInt? { log += "r"; return super.remove(key) }
  override fun remove(key: UInt, value: UInt): Boolean { log += "R"; return super.remove(key, value) }
  override fun getOrDefault(key: UInt, defaultValue: UInt): UInt { log += "d"; return super.getOrDefault(key, defaultValue) }
}
class OCN : ConcurrentHashMap<N, N>() {
  override fun containsKey(key: N): Boolean { log += "k"; return super.containsKey(key) }
  override fun containsValue(value: N): Boolean { log += "v"; return super.containsValue(value) }
  override fun get(key: N): N? { log += "g"; return super.get(key) }
  override fun remove(key: N): N? { log += "r"; return super.remove(key) }
  override fun remove(key: N, value: N): Boolean { log += "R"; return super.remove(key, value) }
  override fun getOrDefault(key: N, defaultValue: N): N { log += "d"; return super.getOrDefault(key, defaultValue) }
}
class OBN : Hashtable<N, UInt>() {
  override fun containsKey(key: N): Boolean { log += "k"; return super.containsKey(key) }
  override fun containsValue(value: UInt): Boolean { log += "v"; return super.containsValue(value) }
  override fun get(key: N): UInt? { log += "g"; return super.get(key) }
  override fun remove(key: N): UInt? { log += "r"; return super.remove(key) }
  override fun remove(key: N, value: UInt): Boolean { log += "R"; return super.remove(key, value) }
  override fun getOrDefault(key: N, defaultValue: UInt): UInt { log += "d"; return super.getOrDefault(key, defaultValue) }
}
open class Tree : TreeMap<Int, Int>()
class SubTree : Tree() {
  override fun getOrDefault(key: Int, defaultValue: Int): Int { log += "d"; return super.getOrDefault(key, defaultValue) }
}
class SubTX : TX() { override fun getOrDefault(key: Int, defaultValue: UInt): UInt { log += "d"; return super.getOrDefault(key, defaultValue) } }
class Inferred : HashMap<UInt, UInt>() { override fun getOrDefault(key: UInt, defaultValue: UInt) = super.getOrDefault(key, defaultValue) }
class RemoveInt : Vector<Int>() { override fun remove(element: Int) = super.remove(element) }
class RemoveUInt : ArrayList<UInt>() { override fun remove(element: UInt) = super.remove(element) }
class Beside : CopyOnWriteArrayList<N>() { fun contains(element: String) = false; override fun contains(element: N): Boolean { log += "c"; return super.contains(element) } }
open class LocalU : ArrayList<UInt>()
class R1 : LocalU() { override fun remove(element: UInt): Boolean { log += "1"; return false } }
class R2 : LU() { override fun remove(element: UInt): Boolean { log += "2"; return false } }
class R3 : LI() { override fun remove(element: Int): Boolean { log += "3"; return false } }
class R4 : RemovesU() { override fun remove(element: UInt): Boolean { log += "4"; return false } }
class R5 : RemovesI() { override fun remove(element: Int): Boolean { log += "5"; return false } }
class R6 : LocalU() { override fun remove(element: UInt) = false }
open class LS : ArrayList<String>()
open class LNI : ArrayList<Int?>()
class O1 : LS() { fun remove(index: Int): Boolean { log += "o"; return false } }
class O2 : LNI() { fun remove(index: Int): Boolean { log += "o"; return false } }
class O3 : LocalU() { fun remove(index: Int, b: Boolean = true): Boolean { log += "o"; return false } }
class O4 : ArrayList<Int?>() { fun contains(x: Int): Boolean { log += "o"; return false } }
class O5 : HashMap<Int?, String>() { fun get(k: Int): String? { log += "o"; return "o" }; override fun get(key: Int?): String? { log += "g"; return super.get(key) } }
class O6 : ArrayList<Int?>() { fun remove(x: Int): Boolean { log += "o"; return false } }
open class VOI : Vector<Int?>() { override fun remove(element: Int?) = super.remove(element) }
class O7 : VOI() { fun remove(index: Int): Boolean { log += "o"; return false } }
class O8 : ArrayList<Int>() { fun contains(e: Int?): Boolean { log += "o"; return false }; override fun contains(element: Int): Boolean { log += "c"; return super.contains(element) } }
class O9 : HashMap<Int, String>() { fun get(e: Int?): String? { log += "o"; return "o" }; override fun get(key: Int): String? { log += "g"; return super.get(key) } }
interface Gen { fun <T> contains(x: Int): Boolean; fun <T> remove(x: Int): Boolean }
open class LSI : HashSet<Int>()
class O11 : LSI(), Gen { override fun <T> contains(x: Int): Boolean { log += "o"; return false }; override fun <T> remove(x: Int): Boolean { log += "o"; return false } }
class O12 : LocalU() { fun <T> remove(x: UInt): Boolean { log += "o"; return false } }
class O10 : AbstractMutableMap<Int, String>() { override val entries = HashMap<Int, String>().entries; override fun put(key: Int, value: String): String? = null
  fun remove(key: Int, value: String): Boolean { log += "r"; return true } }
class O13 : TreeMap<Int?, String>(compareBy<Int?> { it }) { fun remove(k: Int, v: String): Boolean { log += "o"; return false } }
fun <T> removes(x: MutableCollection<T>, v: T) = t("removes") { x.add(v); "${x.remove(v)} ${x.remove(v)} ${x.size}" }
class FinalKeys : J<UInt, UInt>()
open class Backed : AbstractMutableList<UInt>() { val l = mutableListOf(1u); override val size get() = l.size; override fun get(index: Int) = l[index]; override fun set(index: Int, element: UInt) = l.set(index, element)
  override fun add(index: Int, element: UInt) = l.add(index, element); override fun removeAt(index: Int) = l.removeAt(index) }
class SubBacked : Backed() { override val size: Int get() { log += "s"; return super.size } }
fun run0() {
  nulls("VI", VI(), 1); nulls("VU", VU(), 1u); nulls("VN", VN(), N("a")); nulls("WI", WI(), 1); nulls("WU", WU(), 1u); nulls("WN", WN(), N("a")); nulls("LI", LI(), 1); nulls("LU", LU(), 1u); nulls("LN", LN(), N("a")); nulls("DI", DI(), 1); nulls("DU", DU(), 1u); nulls("DN", DN(), N("a")); nulls("SI", SI(), 1); nulls("SU", SU(), 1u); nulls("SN", SN(), N("a")); nulls("HI", HI(), 1); nulls("HU", HU(), 1u); nulls("HN", HN(), N("a"))
  nulls("MI", MI(), 1); nulls("MU", MU(), 1u); nulls("MN", MN(), N("a")); nulls("KI", KI(), 1); nulls("KU", KU(), 1u); nulls("KN", KN(), N("a")); nulls("TI", TI(), 1); nulls("TU", TU(), 1u); nulls("TN", TN(), N("a")); nulls("CI", CI(), 1); nulls("CU", CU(), 1u); nulls("CN", CN(), N("a")); nulls("JI", JI(), 1); nulls("JU", JU(), 1u); nulls("JN", JN(), N("a")); nulls("BI", BI(), 1); nulls("BU", BU(), 1u); nulls("BN", BN(), N("a"))
  t("VI") { val x = VI(); x.add(1); x.add(1); println("${x.contains(1)} ${x.remove(1)} ${x.size}"); "${x.indexOf(1)} ${x.lastIndexOf(1)} ${x.removeAt(0)}" }
  t("VU") { val x = VU(); x.add(1u); x.add(1u); println("${x.contains(1u)} ${x.remove(1u)} ${x.size}"); "${x.indexOf(1u)} ${x.lastIndexOf(1u)} ${x.removeAt(0)}" }
  t("VN") { val x = VN(); x.add(N("a")); x.add(N("a")); println("${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}"); "${x.indexOf(N("a"))} ${x.lastIndexOf(N("a"))} ${x.removeAt(0)}" }
  t("WI") { val x = WI(); x.add(1); x.add(1); println("${x.contains(1)} ${x.remove(1)} ${x.size}"); "${x.indexOf(1)} ${x.lastIndexOf(1)} ${x.removeAt(0)}" }
  t("WU") { val x = WU(); x.add(1u); x.add(1u); println("${x.contains(1u)} ${x.remove(1u)} ${x.size}"); "${x.indexOf(1u)} ${x.lastIndexOf(1u)} ${x.removeAt(0)}" }
  t("WN") { val x = WN(); x.add(N("a")); x.add(N("a")); println("${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}"); "${x.indexOf(N("a"))} ${x.lastIndexOf(N("a"))} ${x.removeAt(0)}" }
  t("LI") { val x = LI(); x.add(1); x.add(1); println("${x.contains(1)} ${x.remove(1)} ${x.size}"); "${x.indexOf(1)} ${x.lastIndexOf(1)} ${x.removeAt(0)}" }
  t("LU") { val x = LU(); x.add(1u); x.add(1u); println("${x.contains(1u)} ${x.remove(1u)} ${x.size}"); "${x.indexOf(1u)} ${x.lastIndexOf(1u)} ${x.removeAt(0)}" }
}
fun run1() {
  t("LN") { val x = LN(); x.add(N("a")); x.add(N("a")); println("${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}"); "${x.indexOf(N("a"))} ${x.lastIndexOf(N("a"))} ${x.removeAt(0)}" }
  t("DI") { val x = DI(); x.add(1); x.add(1); println("${x.contains(1)} ${x.remove(1)} ${x.size}") }
  t("DU") { val x = DU(); x.add(1u); x.add(1u); println("${x.contains(1u)} ${x.remove(1u)} ${x.size}") }
  t("DN") { val x = DN(); x.add(N("a")); x.add(N("a")); println("${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}") }
  t("SI") { val x = SI(); x.add(1); "${x.contains(1)} ${x.remove(1)} ${x.size}" }
  t("SU") { val x = SU(); x.add(1u); "${x.contains(1u)} ${x.remove(1u)} ${x.size}" }
  t("SN") { val x = SN(); x.add(N("a")); "${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}" }
  t("HI") { val x = HI(); x.add(1); "${x.contains(1)} ${x.remove(1)} ${x.size}" }
  t("HU") { val x = HU(); x.add(1u); "${x.contains(1u)} ${x.remove(1u)} ${x.size}" }
}
fun run2() {
  t("HN") { val x = HN(); x.add(N("a")); "${x.contains(N("a"))} ${x.remove(N("a"))} ${x.size}" }
  t("MI") { val x = MI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
  t("MU") { val x = MU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("MN") { val x = MN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  t("KI") { val x = KI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
  t("KU") { val x = KU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("KN") { val x = KN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  t("TI") { val x = TI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
  t("TU") { val x = TU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("TN") { val x = TN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  t("CI") { val x = CI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
}
fun run3() {
  t("CU") { val x = CU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("CN") { val x = CN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  t("JI") { val x = JI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
  t("JU") { val x = JU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("JN") { val x = JN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  t("BI") { val x = BI(); x[1] = 1; "${x[1]} ${x.containsKey(1)} ${x.containsValue(1)} ${x.getOrDefault(1, 1)} ${x.keys.size} ${x.remove(1, 1)} ${x.remove(1)}" }
  t("BU") { val x = BU(); x[1u] = 1u; "${x[1u]} ${x.containsKey(1u)} ${x.containsValue(1u)} ${x.getOrDefault(1u, 1u)} ${x.keys.size} ${x.remove(1u, 1u)} ${x.remove(1u)}" }
  t("BN") { val x = BN(); x[N("a")] = N("a"); "${x[N("a")]} ${x.containsKey(N("a"))} ${x.containsValue(N("a"))} ${x.getOrDefault(N("a"), N("a"))} ${x.keys.size} ${x.remove(N("a"), N("a"))} ${x.remove(N("a"))}" }
  run { val x = OVU(); val y: MutableList<UInt> = x; y.add(1u); y.add(1u); t("OVU") { "${x.contains(1u)} ${y.contains(1u)} ${y.indexOf(1u)} ${y.removeAt(0)} ${y.remove(1u)} ${y.size}" } }
  run { val x = OWN(); val y: MutableList<N> = x; y.add(N("a")); y.add(N("a")); t("OWN") { "${x.contains(N("a"))} ${y.contains(N("a"))} ${y.indexOf(N("a"))} ${y.removeAt(0)} ${y.remove(N("a"))} ${y.size}" } }
  run { val x = OLI(); val y: MutableList<Int> = x; y.add(1); y.add(1); t("OLI") { "${x.contains(1)} ${y.contains(1)} ${y.indexOf(1)} ${y.removeAt(0)} ${y.remove(1)} ${y.size}" } }
  run { val x = OLU(); val y: MutableList<UInt> = x; y.add(1u); y.add(1u); t("OLU") { "${x.contains(1u)} ${y.contains(1u)} ${y.indexOf(1u)} ${y.removeAt(0)} ${y.remove(1u)} ${y.size}" } }
}
fun run4() {
  run { val x = PVU(); val y: MutableList<UInt> = x; y.add(1u); y.add(1u); t("PVU") { "${x.contains(1u)} ${y.contains(1u)} ${y.indexOf(1u)} ${y.removeAt(0)} ${y.remove(1u)} ${y.size}" } }
  run { val x = PVN(); val y: MutableList<N> = x; y.add(N("a")); y.add(N("a")); t("PVN") { "${x.contains(N("a"))} ${y.contains(N("a"))} ${y.indexOf(N("a"))} ${y.removeAt(0)} ${y.remove(N("a"))} ${y.size}" } }
  run { val x = PWN(); val y: MutableList<N> = x; y.add(N("a")); y.add(N("a")); t("PWN") { "${x.contains(N("a"))} ${y.contains(N("a"))} ${y.indexOf(N("a"))} ${y.removeAt(0)} ${y.remove(N("a"))} ${y.size}" } }
  run { val x = OMI(); val y: MutableMap<Int, Int> = x; y[1] = 1; t("OMI") { "${x[1]} ${y[1]} ${y.containsKey(1)} ${y.containsValue(1)} ${y.getOrDefault(1, 1)} ${y.remove(1, 1)} ${y.remove(1)} ${y.size}" } }
  run { val x = OTU(); val y: MutableMap<Int, UInt> = x; y[1] = 1u; t("OTU") { "${x[1]} ${y[1]} ${y.containsKey(1)} ${y.containsValue(1u)} ${y.getOrDefault(1, 1u)} ${y.remove(1, 1u)} ${y.remove(1)} ${y.size}" } }
  run { val x = OBU(); val y: MutableMap<UInt, UInt> = x; y[1u] = 1u; t("OBU") { "${x[1u]} ${y[1u]} ${y.containsKey(1u)} ${y.containsValue(1u)} ${y.getOrDefault(1u, 1u)} ${y.remove(1u, 1u)} ${y.remove(1u)} ${y.size}" } }
  run { val x = OCN(); val y: MutableMap<N, N> = x; y[N("a")] = N("a"); t("OCN") { "${x[N("a")]} ${y[N("a")]} ${y.containsKey(N("a"))} ${y.containsValue(N("a"))} ${y.getOrDefault(N("a"), N("a"))} ${y.remove(N("a"), N("a"))} ${y.remove(N("a"))} ${y.size}" } }
  run { val x = OBN(); val y: MutableMap<N, UInt> = x; y[N("a")] = 1u; t("OBN") { "${x[N("a")]} ${y[N("a")]} ${y.containsKey(N("a"))} ${y.containsValue(1u)} ${y.getOrDefault(N("a"), 1u)} ${y.remove(N("a"), 1u)} ${y.remove(N("a"))} ${y.size}" } }
  t("SubTree") { val y: MutableMap<Int, Int> = SubTree(); y[1] = 2; "${y.getOrDefault(1, 3)} ${y.getOrDefault(2, 3)}" }
  t("SubTX") { val y: MutableMap<Int, UInt> = SubTX(); y[1] = 2u; "${y.getOrDefault(1, 3u)} ${y.getOrDefault(2, 3u)}" }; t("FinalKeys") { val x = FinalKeys(); x[1u] = 2u; "${x.keys} ${(x as Map<UInt, UInt>).keys}" }
  t("Inferred") { val y: MutableMap<UInt, UInt> = Inferred(); y[1u] = 2u; @Suppress("UNCHECKED_CAST") "${y.getOrDefault(1u, 3u)} ${(y as Map<Any?, UInt>).getOrDefault(null, 3u)}" }; nulls("RemoveInt", RemoveInt(), 1); nulls("RemoveUInt", RemoveUInt(), 1u)
  t("Beside") { val y: MutableList<N> = Beside(); y.add(N("a")); y.contains(N("a")) }
  t("O13") { val x: MutableMap<Int?, String> = O13(); x[1] = "a"; x.remove(1, "a") }; t("O10") { val x: MutableMap<Int, String> = O10(); x.remove(1, "a") }; removes(O7(), 1); removes(O11(), 1); removes(O12(), 1u); t("O8") { val x: MutableList<Int> = O8(); x.add(1); x.contains(1) }; t("O9") { val x: MutableMap<Int, String> = O9(); x[1] = "a"; x[1] }; removes(O6(), 1); t("O4") { val x: MutableList<Int?> = O4(); x.add(1); x.add(null); "${x.contains(1)} ${x.contains(null)}" }; t("O5") { val x: MutableMap<Int?, String> = O5(); x[1] = "a"; x[null] = "b"; "${x[1]} ${x[null]}" }
  removes(O1(), "a"); removes(O2(), 1); removes(O2(), null); removes(O3(), 1u); t("overloads") { "${O1().remove(1)} ${O2().remove(1)}" }
  removes(R1(), 1u); removes(R2(), 1u); removes(R3(), 1); removes(R4(), 1u); removes(R5(), 1); nulls("R6", R6(), 1u); t("own") { val x = R4(); x.add(1u); val y = RemovesU(); y.add(1u); val z = RemovesI(); z.add(1); "${x.remove(1u)} ${y.remove(1u)} ${z.remove(1)}" }
  t("SubBacked") { SubBacked().size }
  for (c in listOf(VI::class.java, VU::class.java, LI::class.java, LU::class.java, HI::class.java, HU::class.java, TI::class.java, TU::class.java, CI::class.java, CU::class.java, JI::class.java, JU::class.java, BI::class.java, BU::class.java)) lists(c)
}
fun main() { run0(); run1(); run2(); run3(); run4() }
