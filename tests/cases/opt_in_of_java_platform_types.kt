// FILE: lib/Tree.kt
package lib

@RequiresOptIn annotation class Detail

@Detail interface Part
@Detail open class Item : Part { override fun toString() = "item" }
// FILE: Tree.java
import java.util.List;
import lib.Item;
import lib.Part;

public class Tree<T extends Part> {
    public static class Leaf extends Tree<Item> {}
    public static class Node extends Tree<Item> {}
    public static Item item() { return new Item(); }
    public static List<Item> items() { return List.of(new Item()); }
}
// FILE: Main.kt
fun trees(a: Tree.Leaf, b: Tree.Node) = listOf(a, b)

fun main() {
    println(trees(Tree.Leaf(), Tree.Node()).map { it.javaClass.name })
    println(Tree.item())
    println(Tree.items().size)
}
