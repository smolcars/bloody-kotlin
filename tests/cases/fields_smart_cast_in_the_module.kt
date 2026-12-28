// CASE: of the module
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Target({ElementType.FIELD,ElementType.TYPE_USE})
public @interface Nullable {}
// FILE: Binding.java
import org.jetbrains.annotations.Nullable;
public class Binding {
    @Nullable public final String first;
    @Nullable public final String second;
    public Binding(String first, String second) {this.first=first;this.second=second;}
    public static Binding inflate() {return new Binding("abc","ab");}
}
// FILE: Main.kt
class Layout {
    private val binding = Binding.inflate()
    fun test() = binding.first != null && binding.second != null && binding.first.length > binding.second.length
}
fun main() { check(Layout().test()) }
// CASE: of a library
// REJECT: nullable receiver
// FILE: lib/org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
import java.lang.annotation.*;
@Target({ElementType.FIELD,ElementType.TYPE_USE})
public @interface Nullable {}
// FILE: lib/Binding.java
import org.jetbrains.annotations.Nullable;
public class Binding {
    @Nullable public final String first;
    @Nullable public final String second;
    public Binding(String first, String second) {this.first=first;this.second=second;}
    public static Binding inflate() {return new Binding("abc","ab");}
}
// FILE: Main.kt
class Layout {
    private val binding = Binding.inflate()
    fun test() = binding.first != null && binding.second != null && binding.first.length > binding.second.length
}
fun main() { check(Layout().test()) }
