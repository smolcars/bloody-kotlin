// REJECT: unresolved reference: set
// Outside of its class, a reference to `bal` is a KProperty1, also beside one to a property that can be set.
class Acc(o: Int) { var bal = o; private set; var q = 1 }
fun main() {
  val a = Acc(1)
  listOf("b" to Acc::bal, "q" to Acc::q)[0].second.set(a, 2)
}
