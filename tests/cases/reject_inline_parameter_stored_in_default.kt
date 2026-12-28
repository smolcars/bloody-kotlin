// REJECT: illegal usage of inline-parameter 'block' in 'member'
// The return type isn't written, so the body is checked before the default value.
class Owner {
    inline fun member(block: () -> Int, noinline other: () -> Int = block) = block() + other()
}

fun main() {
    println(Owner().member({ 1 }, { 2 }))
}
