// REJECT: 'one' overrides nothing
// The array of Sub's vararg isn't null: it inherits Base's annotation.
// FILE: androidx/annotation/NonNull.java
package androidx.annotation;
public @interface NonNull { }
// FILE: Base.java
import androidx.annotation.NonNull;
public class Base { public String one(@NonNull Object... a) { return "one"; } }
// FILE: Sub.java
public class Sub extends Base { public String one(Object... a) { return "two"; } }
// FILE: Main.kt
class U : Sub() { override fun one(a: Array<out Any>?) = "k" }
fun main() { println((U() as Base).one("a")) }
