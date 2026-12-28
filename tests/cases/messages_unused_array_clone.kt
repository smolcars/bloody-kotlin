// MESSAGES: -Xreturn-value-checker=check
// The clone of an array may stay unused, as opposed to an array itself and its other members.
fun call(block: () -> Unit) = block()

fun main() {
    val names = arrayOf("a")
    names.clone()
    names.copyOf()
    intArrayOf(1).clone()
    intArrayOf(1)
    arrayOf("b").clone()
    arrayOf("b")
    val maybe: Array<String>? = names
    maybe?.clone()
    maybe?.copyOf()
    names.let { it.clone() }
    names.let { it.copyOf() }
    call { names.clone() }
    call { names.copyOf() }
    call(names::clone)
    call(names::copyOf)
    names[0]
    names.size
}
