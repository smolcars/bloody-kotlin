// The type that a property declares is its getter's: a null that Java returns
// is refused within the getter's try, as in one with a type of its own.
// FILE: Main.kt
val a: String get() = try { J.s() } catch (e: Exception) { "caught" }
val b get() = try { J.s() } catch (e: Exception) { "caught" }
val c: Int get() = try { J.i() } catch (e: Exception) { 3 }
val Int.d: String get() = try { J.s() } catch (e: Exception) { "caught" }
val Int.e get() = try { J.s() } catch (e: Exception) { "caught" }
inline val Int.f: String get() = try { J.s() } catch (e: Exception) { "caught" }
class K {
    val a: String get() = try { J.s() } catch (e: Exception) { "caught" }
    val Int.d: String get() = try { J.s() } catch (e: Exception) { "caught" }
    fun d() = 1.d
}
interface I { val a: String get() = try { J.s() } catch (e: Exception) { "caught" } }
object O : I
fun p(f: () -> Any?) = println(try { f() } catch (e: Exception) { e.javaClass.simpleName })
fun main() {
    p { a }; p { b }; p { c }; p { 1.d }; p { 1.e }; p { 1.f }; p { K().a }; p { K().d() }; p { O.a }
}
// FILE: J.java
import org.jetbrains.annotations.NotNull;
public class J {
    @NotNull public static String s() { return null; }
    public static Integer i() { return null; }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS) public @interface NotNull {}
