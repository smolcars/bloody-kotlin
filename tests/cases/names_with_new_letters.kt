// CASE: names with letters of Unicode 12
// NAMES:
enum class Երկիր { ա }
class ꭰ(val Ა: Int)
fun main() { val ā٢ = ꭰ(1).Ა; println("$ā٢ ${Երկիր.ա}") }
// CASE: a letter of Unicode 13
// REJECT: Expecting property name or receiver type
val ࢾ = 1
// CASE: a letter of Unicode 14 in a name
// REJECT: Property getter or setter expected
val aࡰ = 1
// CASE: a digit of Unicode 15 in a name
// REJECT: Property getter or setter expected
val a𑽐 = 1
