// The lambdas here jump, assign variables around them, and declare functions and classes. Each is checked twice.

fun <T> both(f: () -> T, g: () -> T): List<T> = listOf(f(), g())

fun <T> later(f: () -> T): T = f()

inline fun <T> once(f: () -> T): T = f()

fun pairOfLambdas(s: String?): List<List<(Int) -> Int>> { var r = s; return both({ val n = r?.length ?: 0; listOf({ it + n }) }, { val m = r?.length ?: 1; listOf({ it * m }) }) }

fun jumpsOutOfLoop(s: List<String>): List<(Int) -> Int> { var n = 0; for (x in s) { val l: List<(Int) -> Int> = run { if (x == "c") break; if (x == "b") continue; n += x.length; listOf({ it + n }) }; n += l[0](1) }; return listOf({ it + n }) }

fun labeledReturn(s: String?): List<(Int) -> Int> = run { if (s == null) return@run listOf({ it - 1 }); val n = s.length; listOf({ it + n }) }

fun assignedAround(): List<(Int) -> Int> { var n = 1; val r: List<(Int) -> Int> = run { n++; n += 2; val add = { n += 5 }; add(); listOf({ it + n }) }; n *= 2; return r }

fun localFunctions(): List<(Int) -> Int> { fun twice(x: Int): Int { return x * 2 }; return run { val k = 3; fun deep(x: Int): Int { return if (x > 5) x else deep(twice(x) + k) }; listOf({ deep(it) }) } }

class Outer(val v: Int) { fun f(): List<(Int) -> Int> = run { val o = object { fun g() = v + 1 }; listOf({ it + o.g() + this.v }) }
  fun h(): List<(Int) -> Int> = later { class In(val w: Int) { fun g() = v + w }; val i = In(2); listOf({ it + i.g() + v }) } }

fun castStatement(x: Any): List<(Int) -> Int> = run { x as String; val n = x.length; val (p, q) = Pair(n, x); listOf({ it + p + q.length }) }

fun lambdaInLambda(): List<List<(Int) -> Int>> = run { val k = 1; run { val m = k + 1; listOf(listOf({ it + k + m })) } }

fun inMap(): Map<String, (Int) -> Int> = later { val z = 4; mapOf("a" to run { val y = z; { it + y + z } }) }

fun returnsInTry(x: Int?): List<(Int) -> Int> = once { val y = x ?: return emptyList(); try { require(y > 0); listOf({ it + y }) } catch (e: Exception) { listOf({ -it }) } finally { println("fin") } }

fun parametersOfBoth(): List<(Int) -> Int> = 5.let { a -> a.let { b -> listOf({ it + a + b }) } }

fun receiver(): List<(String) -> Int> = with("abc") { val n = length; listOf({ it.length + n + length }) }

fun longElements(): Long = run { val xs = longArrayOf(1, 2); xs[0] += 5; xs[1]--; if (xs[0] > 100) 1 else xs[0] + xs[1] }

inline fun <T> ending(end: () -> Unit, block: () -> T): T = try { block() } finally { end() }

// The `return` leads to the function around both lambdas.
fun returnsFromSecond(x: Int): String = ending({ println("end ${x + 1}") }) { if (x < 3) return "block"; "last" }

fun returnsFromBoth(x: Int): String = try { ending({ println("end $x"); if (x == 1) return "end" }) { if (x < 3) return "block"; "last" } } catch (e: IllegalStateException) { "$e" }

fun main() {
    println(pairOfLambdas("ab").map { it[0](3) })
    println(jumpsOutOfLoop(listOf("a", "b", "c", "d"))[0](1))
    println(labeledReturn(null)[0](1))
    println(labeledReturn("abc")[0](1))
    println(assignedAround()[0](1))
    println(localFunctions()[0](1))
    println(Outer(3).f()[0](1))
    println(Outer(3).h()[0](1))
    println(castStatement("ab")[0](1))
    println(lambdaInLambda()[0][0](1))
    println(inMap()["a"]!!(1))
    println(returnsInTry(null).size)
    println(returnsInTry(2)[0](1))
    println(returnsInTry(-2)[0](1))
    println(parametersOfBoth()[0](1))
    println(receiver()[0]("a"))
    println(longElements())
    println((1..3).map { returnsFromSecond(it) + returnsFromBoth(it) })
}
