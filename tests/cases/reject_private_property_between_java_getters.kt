// REJECT: inherits many implementations of it
// A private property overrides nothing, so the two getters still clash. kotlinc reports VIRTUAL_MEMBER_HIDDEN.
// FILE: Left.java
public class Left implements LeftSide<Integer> {
    public Integer getSide() { return 1; }
}
// FILE: Right.java
public interface Right extends RightSide<Integer> {
    default Integer getSide() { return 2; }
}
// FILE: Main.kt
interface LeftSide<T> { val side: T }
interface RightSide<T> { val side: T }
class Both : Left(), Right { private val side: Int? = 3 }

fun main() { println(Both()) }
