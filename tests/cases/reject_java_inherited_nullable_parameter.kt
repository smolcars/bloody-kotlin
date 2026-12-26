// REJECT: 'one' overrides nothing
// Sub's parameter can be null too: it inherits Base's annotation.
// FILE: androidx/annotation/Nullable.java
package androidx.annotation;
public @interface Nullable { }
// FILE: Base.java
import androidx.annotation.Nullable;
public class Base { public String one(@Nullable Object a) { return "one"; } }
// FILE: Sub.java
public class Sub extends Base { public String one(Object a) { return "two"; } }
// FILE: Main.kt
class U : Sub() { override fun one(a: Any) = "k" }
fun main() { println((U() as Base).one("a")) }
