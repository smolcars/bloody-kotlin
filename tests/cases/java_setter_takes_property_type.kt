// The getter gives a Java property its type, whatever its setter's parameter says.
fun main() {
    val s = Site<Int>()
    val name: String? = "a"
    s.name = name
    println(s.name)
    s.name = null
    println(s.apply { this.name = name }.name)
    s.items = listOf(1)
    println(s.items)
    s.items = null
    s.item = null
    val item: Int? = s.item
    println(item)
}
// FILE: Site.java
import org.jetbrains.annotations.NotNull;
import java.util.List;
public class Site<E> {
    private String name; private List<E> items; private E item;
    public String getName() { return name; }
    public void setName(@NotNull String x) { name = x; }
    public List<E> getItems() { return items; }
    @SuppressWarnings("unchecked") public void setItems(@NotNull List<? extends E> x) { items = (List<E>) x; }
    public E getItem() { return item; }
    public void setItem(@NotNull E x) { item = x; }
}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull { }
