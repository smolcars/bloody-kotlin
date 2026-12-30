// A `noinline` lambda parameter of a library inline function receiving a boxed Java `@NotNull` primitive is not kept boxed.
// FILE: lib/org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE})
public @interface NotNull {}

// FILE: lib/JBox.java
import org.jetbrains.annotations.NotNull;
public class JBox {
    @NotNull public static Integer nnIntOk() { return 7; }
    @NotNull public static Integer nnIntNull() { return null; }
}

// FILE: lib/InlineLib.kt
package lib
inline fun <T> applyTo(x: T, noinline f: (T) -> Int): Int = f(x)
inline fun <T> T.applyExt(noinline f: (T) -> Int): Int = f(this)

// FILE: Main.kt
import lib.*
fun main() {
    println(applyTo(JBox.nnIntOk()) { it + 1 })
    println(JBox.nnIntOk().applyExt { it + 2 })
    println(try { applyTo(JBox.nnIntNull()) { it + 1 } } catch (e: Throwable) { e.javaClass.simpleName })
    println(try { JBox.nnIntNull().applyExt { it + 2 } } catch (e: Throwable) { e.javaClass.simpleName })
}
