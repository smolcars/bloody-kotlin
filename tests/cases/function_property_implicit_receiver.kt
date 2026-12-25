class V {
  var onFail: () -> Unit = { println("default") }
  fun onFail(f: () -> Unit) { onFail = f }
  fun a() { onFail(); this.onFail(); this@V.onFail(); run { onFail() }; with("x") { onFail(); this@V.onFail() } }
  inner class I { fun b() { onFail(); this@V.onFail() } }
}
fun main() { val v = V(); v.a(); v.onFail(); v.I().b(); v.apply { onFail(); onFail { println("x") }; onFail() } }
