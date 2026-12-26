// REJECT: type inference failed. The value of the type parameter 'K' must be mentioned in input types
fun main() {
  val m: Map<String, Int> = mapOf("a" to 1)
  println(m.getOrDefault(3, null))
}
