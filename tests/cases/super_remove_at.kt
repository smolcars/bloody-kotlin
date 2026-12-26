import java.util.*

// super.removeAt of a class that extends a Java list is the list's remove(int).
class L : LinkedList<String>() { override fun removeAt(index: Int): String { println("l$index"); return super.removeAt(index) }; fun g() = super.removeAt(0) }
open class V : Vector<Int>() { override fun removeAt(index: Int): Int = super.removeAt(index) + 100; fun two() = super.removeAt(0) }
class W : V() { override fun removeAt(index: Int): Int = super.removeAt(index) + 1000 }
class I : ArrayList<Int>() {
    override fun remove(element: Int): Boolean { println("e"); return super.remove(element) }
    override fun removeAt(index: Int): Int { println("i"); return super.removeAt(index) }
}
fun main() {
    val l = L(); l.add("x"); l.add("y"); println(l.removeAt(0)); println(l.g())
    val v = V(); v.add(1); v.add(2); println(v.removeAt(1)); println(v.two())
    val w = W(); w.add(1); w.add(2); println(w.removeAt(1)); println((w as MutableList<Int>).removeAt(0))
    val i = I(); i.add(10); i.add(20); println(i.remove(20)); println(i.removeAt(0)); println(i)
}
