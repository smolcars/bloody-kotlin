// Two extension properties that differ only in a context parameter both
// apply where its argument is found: a use of them is ambiguous.
// REJECT: overload resolution ambiguity: size
// FILE: Main.kt
class Scale
class Box

context(scale: Scale) val Box.size get() = 1
val Box.size get() = 2

context(scale: Scale) fun sizeOf(box: Box) = box.size

fun main() = context(Scale()) { println(sizeOf(Box())) }
