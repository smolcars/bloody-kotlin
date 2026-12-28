// CASE: warnings
// NAMES:
// FILE: p/J.java
package p;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface J {
    int a() default 1;
    String value();
    Class<?> k() default Object.class;
    String[] tags() default {};
}
// FILE: Main.kt
import p.J

@J("x", a = 2, k = String::class, tags = ["t"])
class Annotated

fun main() {
    val j = J("x", 2, String::class, arrayOf("t"))
    println(j)
    println(j.a + 1)
    println(j.k)
    println(j.tags.toList())
    println(j == Annotated::class.java.getAnnotation(J::class.java))
    println(Annotated::class.java.getAnnotation(J::class.java) == j)
    println(j.hashCode() == Annotated::class.java.getAnnotation(J::class.java).hashCode())
    println(j == J(value = "y", a = 2, k = String::class, tags = arrayOf("t")))
}
// CASE: run
// FILE: p/J.java
package p;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface J {
    int a() default 1;
    String value();
    Class<?> k() default Object.class;
    String[] tags() default {};
}
// FILE: Main.kt
import p.J

@J("x", a = 2, k = String::class, tags = ["t"])
class Annotated

fun main() {
    val j = J("x", 2, String::class, arrayOf("t"))
    println(j)
    println(j.a + 1)
    println(j.k)
    println(j.tags.toList())
    println(j == Annotated::class.java.getAnnotation(J::class.java))
    println(Annotated::class.java.getAnnotation(J::class.java) == j)
    println(j.hashCode() == Annotated::class.java.getAnnotation(J::class.java).hashCode())
    println(j == J(value = "y", a = 2, k = String::class, tags = arrayOf("t")))
}
