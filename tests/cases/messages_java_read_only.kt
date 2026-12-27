// MESSAGES: -Xjspecify-annotations=warn -Xnullability-annotations=@org.jspecify.annotations:warn -Xnullability-annotations=@kotlin.annotations.jvm:warn
// Collections from Java that are read-only by an annotation that kotlinc only warns by.
// FILE: kotlin/annotations/jvm/ReadOnly.java
package kotlin.annotations.jvm;
@java.lang.annotation.Target({java.lang.annotation.ElementType.METHOD, java.lang.annotation.ElementType.FIELD}) public @interface ReadOnly {}
// FILE: J.java
import java.util.*;
import kotlin.annotations.jvm.ReadOnly;
public class J {
    @ReadOnly public static List<String> list() { return new ArrayList<>(); }
    @ReadOnly public static Map<String, Integer> map() { return new HashMap<>(); }
    @ReadOnly public static List<String> field = new ArrayList<>();
    public static List<String> plain() { return new ArrayList<>(); }
}
// FILE: Main.kt
fun take(l: MutableList<String>) = println(l)
fun changes() {
    J.list().add("a")
    J.field.clear()
    J.plain().add("a")
    println(J.list().size)
    J.map().put("a", 1)
}
fun values() {
    val a: MutableList<String> = J.list()
    val b: List<String> = J.list()
    take(J.list())
    take(J.plain())
    println(a + b)
}
