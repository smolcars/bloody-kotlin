// remove(element: Int) of a class over a Java list is no override of
// Java's remove(int), which is removeAt to Kotlin.
class Bag : ArrayList<Int>() {
  override fun remove(element: Int) = element == 3
  override fun removeAt(index: Int) = 100 + index
}
class One : java.util.AbstractList<Int>() {
  override val size = 1
  override fun get(index: Int) = 9
  override fun remove(element: Int) = true
}
class Ids : HashSet<Int>() { override fun remove(element: Int) = element == 3 }

fun main() {
  val l: MutableList<Int> = Bag()
  println("${l.remove(3)} ${l.remove(4)} ${l.removeAt(1)}")
  val c: MutableCollection<Int> = Bag()
  println("${c.remove(3)} ${Bag().remove(3)} ${Bag().removeAt(3)}")
  println("${One().remove(1)} ${(Ids() as MutableSet<Int>).remove(3)} ${Ids().remove(4)}")
}
