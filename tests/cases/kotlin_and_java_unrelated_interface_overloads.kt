// A class inheriting a Kotlin method and an unrelated Java interface method with different nullability keeps both overloads.
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Retention(RetentionPolicy.CLASS)
@Target({ElementType.METHOD, ElementType.PARAMETER, ElementType.FIELD, ElementType.TYPE_USE})
public @interface NotNull {}

// FILE: Named.java
public interface Named extends CharSequence {}

// FILE: J.java
import org.jetbrains.annotations.NotNull;
public interface J {
    Named bar(@NotNull String s);
}

// FILE: Impl.java
public class Impl implements Both {
    public Named bar(String s) {
        return new Named() {
            public int length() { return 0; }
            public char charAt(int i) { return 'a'; }
            public CharSequence subSequence(int a, int b) { return ""; }
        };
    }
}

// FILE: Main.kt
interface K {
    fun bar(s: String?): CharSequence
}
interface Both : K, J

fun over(x: CharSequence) = "CS"
fun over(x: Named) = "Named"

fun main() {
    val x: Both = Impl()
    println(over(x.bar("")) + " " + over(x.bar(null)))
}
