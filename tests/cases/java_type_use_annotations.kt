// Annotations on the types in a Java source: on arguments, bounds, wildcards, arrays and varargs.
// FILE: j/T.java
package j;
import java.lang.annotation.*;
@Target({ElementType.TYPE_USE, ElementType.FIELD}) public @interface T {}
// FILE: j/R.java
package j;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME) @Target(ElementType.TYPE_USE) public @interface R {}
// FILE: j/Foo.java
package j;
import java.util.*;
public class Foo<X extends @T Number, Y extends @T Comparable<Y>> {
    public @T int a = 1;
    public @R @T String s = "s";
    public List<@T String> list = List.of("list");
    public Map<String, List<@R Integer>> nested = Map.of("nested", List.of(2));
    public String @T [] arr = {"arr"};
    public @T String [] el = {"el"};
    public List<? extends @T Number> wild = List.of(3);
    public List<@T ? extends Number> wildSelf = List.of(4);
    public @T String m(@T int x, List<@T String> y, @T String... z) { return x + y.get(0) + z.length; }
    public <Z extends @R Object> Z same(Z z) { return z; }
}
// FILE: Main.kt
import j.Foo

fun main() {
    val foo = Foo<Int, String>()
    val a: Int = foo.a
    val list: List<String> = foo.list
    println("$a ${foo.s.length} ${list[0]} ${foo.nested["nested"]!![0] + 1} ${foo.arr[0]} ${foo.el[0].length}")
    println("${foo.wild[0].toInt()} ${foo.wildSelf[0].toLong()} ${foo.m(5, listOf("y"), "a", "b")} ${foo.same("z").length}")
}
