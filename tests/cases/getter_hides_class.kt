import java.util.concurrent.TimeUnit
object Q { fun getTimeUnit(n: Int): TimeUnit = make(); fun make(): TimeUnit { return TimeUnit.DAYS } }
class P { enum class Act(val c: Int) { X(1) }; fun f() = Act.X.c; companion object { fun getAct(i: Int): Act = Act.entries[i] } }
fun main() { println(Q.make()); println(P().f()) }
