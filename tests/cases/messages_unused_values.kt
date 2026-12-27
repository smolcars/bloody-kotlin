// MESSAGES: -Wextra -Xreturn-value-checker=full
// Values that nobody uses, in statements, branches, lambdas and default values.
package values

class Work { fun result(): Int = 1; @IgnorableReturnValue fun step(): Int = 2; var p: Int = 1; val q: Int get() = 2; operator fun plus(n: Int): Work = this; operator fun get(n: Int): Int = n }
open class Parent { @IgnorableReturnValue open fun f(): Int = 1; open fun g(): Int = 1 }
class Child : Parent() { override fun f(): Int = 2; override fun g(): Int = 2 }

fun run2(f: () -> Unit) { f() }
fun value(f: () -> Int): Int = f()

fun statements(work: Work, text: String, flag: Boolean, list: MutableList<Int>, maybe: Work?) {
    text; 1; "a"; work.p; work.q; work + 1; work[1]; text + "b"; flag && flag; !flag; text == "a"; -1
    work.result(); work.step(); Work(); maybe?.result(); maybe?.step(); (work.result()); list.add(1); list.map { it }; text.length
    if (flag) work.result() else work.step(); if (flag) { text } else { 1 }
    when (flag) { true -> work.result(); false -> work.step() }
    try { work.result() } catch (e: Exception) { text } finally { work.q }
    val a = if (flag) { work.result(); 1 } else { work.result() }; println(a)
}

fun lambdas(work: Work, list: List<Int>) {
    run2 { work.result() }; run2 { work.step() }; run2 { if (list.isEmpty()) work.result() else work.step() }; run2(work::result)
    println(value { work.result(); work.result() }); list.forEach { work.result() }; list.forEach { it }
    run { work.result() }; println(run { work.result() }); work.let { it.result() }; work.also { it.result() }; work.apply { result() }
    val f: () -> Unit = { work.result() }; val g = { work.result() }; f(); g(); println(g)
}

fun first(): Int = 1
fun second(): Int = 2
fun guards(x: Any, flag: Boolean) {
    x.let {
        when (it) { is String -> return@let first(); is Int if (flag || return@let second()) -> 0; else -> 0 }
    }
}

class Defaults(val a: Int = run { 1; 2 }) { fun f(b: Int = run { a; 2 }): Int = b; init { a; f() } }
