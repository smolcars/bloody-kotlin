import l.*

class LocalU : ArrayList<UInt>()
class LocalM : HashMap<UInt, UInt>()
class LocalL : ArrayList<Name>()
class SubU : LibU() {
    override fun removeAt(index: Int): UInt = super.removeAt(index)
}
open class OverloadU : ArrayList<UInt>() {
    open fun addAll(items: Collection<String>, flag: Boolean) = flag
}
class OwnList : AbstractMutableList<UInt>() {
    private val backing = mutableListOf<UInt>()
    override val size: Int get() = backing.size
    override fun get(index: Int): UInt = backing[index]
    override fun add(index: Int, element: UInt) = backing.add(index, element)
    override fun removeAt(index: Int): UInt = backing.removeAt(index)
    override fun set(index: Int, element: UInt): UInt = backing.set(index, element)
}

fun exerciseList(label: String, list: MutableList<UInt>) {
    list.add(10u)
    list.add(20u)
    list.addAll(listOf(30u, 40u))
    val removed = list.removeAt(1)
    val removedObj = list.remove(30u)
    val idx = list.indexOf(40u)
    val lastIdx = list.lastIndexOf(10u)
    val hasAll = list.containsAll(listOf(10u, 40u))
    list.retainAll(listOf(10u, 40u))
    list.removeAll(listOf(10u))
    println("$label: removed=$removed obj=$removedObj idx=$idx last=$lastIdx hasAll=$hasAll rest=$list")
}

fun main() {
    exerciseList("LocalU", LocalU())
    exerciseList("LibU", LibU())
    exerciseList("SubU", SubU())
    exerciseList("OwnList", OwnList())

    val m = LocalM()
    m[1u] = 100u
    m.putAll(mapOf(2u to 200u, 3u to 300u))
    println("LocalM: ${m[1u]} ${m.getOrDefault(9u, 99u)} ${m.remove(2u)} ${m.containsKey(3u)} ${m.containsValue(300u)}")

    val lm = LibM()
    lm[5u] = 500u
    lm.putAll(mapOf(6u to 600u))
    println("LibM: ${lm[5u]} ${lm.remove(6u)} ${lm.size}")

    val l = LocalL()
    l.add(Name("a"))
    l.add(Name("b"))
    println("LocalL: ${l.removeAt(0)} $l")

    val ll = LibL()
    ll.add(Name("x"))
    ll.add(Name("y"))
    println("LibL: ${ll.removeAt(0)} $ll")

    val ou = OverloadU()
    println("OverloadU: ${ou.addAll(listOf("a"), true)}")
    val sig = OverloadU::class.java.getMethod("addAll", Collection::class.java, Boolean::class.javaPrimitiveType).genericParameterTypes[0].typeName
    println("OverloadU sig: $sig")
}
// FILE: lib/l/Lib.kt
package l

@JvmInline value class Name(val s: String)
open class LibU : ArrayList<UInt>()
open class LibM : HashMap<UInt, UInt>()
open class LibL : ArrayList<Name>()
