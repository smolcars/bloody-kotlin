// A private nested class inherits an implementation from another one,
// after an object: a companion object's check left no class behind, and
// the interface's abstract property was found instead.

interface Multi { val msg: String; var n: Int; fun f(): String }

class Ad(val q: String) {
  companion object { private const val TAG = "t" }
  private inner class Upd : Vh<Int>() { fun p() = "$msg $n ${f()}" }
  private abstract inner class Vh<T> : Multi {
    override val msg: String get() = q + TAG
    override var n: Int = 3
    override fun f() = "f"
  }
  fun t() = Upd().p()
}

class Obj {
  private object O { val x = 1 }
  private class Low : Mid()
  private open class Mid : High()
  private abstract class High : Multi {
    override val msg = "high${O.x}"
    override var n = 4
    override fun f() = "g"
  }
  fun t(): String { val m: Multi = Low(); m.n++; return "${m.msg} ${m.n} ${m.f()}" }
}

fun main() {
  println(Ad("q").t())
  println(Obj().t())
  class Local { inner class Low : High(); abstract inner class High : Multi { override val msg = "local"; override var n = 6; override fun f() = "i" } }
  val m: Multi = Local().Low()
  println("${m.msg} ${m.n} ${m.f()}")
}
