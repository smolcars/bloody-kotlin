// MESSAGES: -Xnullability-annotations=@org.jetbrains.annotations:warn
// The levels of Java's annotations also count for the compiled classes of a library that isn't a JAR.
// FILE: lib/org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: lib/J.java
package lib;
import org.jetbrains.annotations.*;
public class J {
    public static @Nullable String text() { return null; }
    public static void take(@NotNull String s) {}
}
// FILE: lib/K.kt
package lib
fun sure(): String = J.text() ?: ""
// FILE: Main.kt
import lib.J

fun use(s: String?) {
    J.take(J.text())
    J.take(s)
}
