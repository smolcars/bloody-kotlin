// NAMES:
// The missing name is the only error, not also the type parameter that it leaves unknown.

fun <T> id(x: T): T = x
fun <T> maybe(x: T): T? = x
inline fun <reified T> kept(x: T): T = x

fun main() {
    val on = "".isEmpty()
    val a = if (on) id(missing) else 1
    val b = maybe(missing) ?: 1
    val c = try { id(missing) } catch (e: Exception) { 1 }
    val d = if (on) id(3.missing) else null
    val e = if (on) "a" else kept(id(missing))
    val f = if (on) id(2) else if (a == 1) id(missing) else id(3)
    val g = try { missing } catch (e: Exception) { id(if (on) 1 else 2) }
    println("$a $b $c $d $e $f $g")
}
