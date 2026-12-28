// REJECT: unresolved reference: x
// A hidden property that a Java class inherits stands for the interface's, too.
// FILE: Middle.java
public class Middle extends Base {}
// FILE: Main.kt
open class Base { @Deprecated("", level = DeprecationLevel.HIDDEN) open val x: Int = 1 }
interface Shown { val x: Int }
class Below : Middle(), Shown

fun main() = println(Below().x)
