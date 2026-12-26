// REJECT: 'one' overrides nothing
// Sub's method hides Base's, whose parameter an override could take.
// FILE: androidx/annotation/Nullable.java
package androidx.annotation;
public @interface Nullable { }
// FILE: Base.java
public class Base { public Object one(Object a) { return "one"; } }
// FILE: Sub.java
import androidx.annotation.Nullable;
public class Sub extends Base { public String one(@Nullable Object a) { return "two"; } }
// FILE: Main.kt
class U : Sub() { override fun one(a: Any) = "k" }
fun main() { println((U() as Base).one("a")) }
