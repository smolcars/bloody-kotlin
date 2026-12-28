// The hash code of a value whose type is an interface of a library that nothing else in the program names, as the KClass of a Java annotation: a call of hashCode() on an interface has to go by java.lang.Object.
import p.Inner
import p.Held
import p.make
data class Holder(val held: Held)
fun main() {
    println(Inner(1).hashCode() == Inner(1).hashCode())
    println(Holder(make()).hashCode() == Holder(make()).hashCode())
}
// FILE: lib/p/Inner.java
package p;
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface Inner { int value(); Class<?> c() default Inner.class; }
// FILE: lib/Lib.kt
package p
interface Held
private object Only : Held
fun make(): Held = Only
