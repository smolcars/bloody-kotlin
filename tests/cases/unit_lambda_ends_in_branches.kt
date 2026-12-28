// The Unit that a lambda returns is expected of an if or a when at the end of each branch
// too, so the values of their branches needn't agree.
fun nested(c: Boolean, d: Boolean): () -> Unit = { if (c) { if (d) { if (c) 1u else 300 } } }
fun nestedElse(c: Boolean, d: Boolean): () -> Unit = {
    if (c) { if (d) { if (c) 1u else 300 } } else { if (c) 1u else 300 }
}
fun whens(c: Boolean, d: Boolean): () -> Unit = { when { c -> when { d -> 1u; !d -> 300 } } }
fun given(c: Boolean, d: Boolean) = run<Unit> { if (c) { if (d) { if (c) 1u else 300 } } }
fun elvis(s: String?, c: Boolean): () -> Unit = { s ?: if (c) { if (c) 1u else 300 } else 5 }
// A try beside another branch is a part of the whole, where an integer is an Int already.
fun tryBesideElse(c: Boolean): () -> Unit = { if (c) { try { 1u } catch (e: Exception) { 300 } } else 5 }
fun tryBesideBranch(c: Boolean, d: Boolean): () -> Unit = {
    when { c -> try { if (d) 1u else 300 } finally { }; d -> 5 }
}
fun tryInner(c: Boolean): () -> Unit = { if (c) { if (c) { try { 1u } catch (e: Exception) { 300 } } else 6 } }
fun assertedBesideInt(c: Boolean, i: Int): () -> Unit = { when { c -> (1u)!!; i == 1 -> (300)!!; else -> 5 } }
// The Unit of the empty catch makes it an Any.
fun tryInTry(c: Boolean): () -> Unit = {
    if (c) { try { try { 1u } catch (e: Exception) { 300 } } catch (e: Exception) { } }
}

fun main() {
    nested(true, true)()
    nestedElse(true, false)()
    whens(true, false)()
    given(true, true)
    elvis(null, true)()
    tryBesideElse(true)()
    tryBesideBranch(true, true)()
    tryInner(true)()
    tryInTry(true)()
    assertedBesideInt(false, 1)()
    println("OK")
}
