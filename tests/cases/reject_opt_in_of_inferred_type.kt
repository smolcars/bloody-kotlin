// REJECT: this declaration needs opt-in
// FILE: lib/Tree.kt
package lib

@RequiresOptIn annotation class Detail

@Detail interface Part
@OptIn(Detail::class) open class Tree<T : Part>
@OptIn(Detail::class) class Leaf : Tree<Part>()
@OptIn(Detail::class) class Node : Tree<Part>()
// FILE: Main.kt
fun main() = println(listOf(lib.Leaf(), lib.Node()))
