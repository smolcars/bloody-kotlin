val baq: (String) -> String = { "val" }
fun baq(a: () -> Int) = "fun"
class K { val bar: (String) -> String = { "val" }
  fun bar(a: Int) = "fun"
  fun t() = bar(1) + bar("") + run { bar(1) + bar("") } }
fun main() { println(baq { 1 } + baq("") + K().bar(1) + K().bar("") + K().t()) }
