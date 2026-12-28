// MESSAGES: -Xnullability-annotations=@org.jetbrains.annotations:warn
// The levels of Java's annotations also count where a class of the program hides one of the library's.
// FILE: lib/Hidden.kt
class Hidden
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: J.java
import org.jetbrains.annotations.*;
public class J {
    public static @Nullable String text() { return null; }
    public static void take(@NotNull String s) {}
}
// FILE: Main.kt
class Hidden(val s: String)
fun use(s: String?) {
    J.take(J.text())
    J.take(s)
    println(Hidden(J.text()).s)
}
