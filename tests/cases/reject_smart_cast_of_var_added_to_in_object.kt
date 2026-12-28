// REJECT: smart cast to 'Loud' is impossible
// += counts as an assignment in a nested class, even if it calls plusAssign.
open class Sound { operator fun plusAssign(more: Int) { println(more) } }
class Loud : Sound() { fun shout() = println("loud") }
fun main() {
    var sound = Sound()
    sound = Loud()
    val o = object { fun add() { sound += 1 } }
    o.add()
    sound.shout()
}
