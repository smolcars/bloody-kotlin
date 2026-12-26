// REJECT: type mismatch: inferred type is List<Int>
fun main() { Site<String>().items = listOf(1) }
// FILE: Site.java
import org.jetbrains.annotations.NotNull;
import java.util.List;
public class Site<E> {
    private List<E> items;
    public List<E> getItems() { return items; }
    public void setItems(@NotNull List<E> x) { items = x; }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull { }
