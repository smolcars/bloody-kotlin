// REJECT: 'one' overrides nothing
// An annotation on a Java vararg says that the array isn't null.
// FILE: androidx/annotation/NonNull.java
package androidx.annotation;
public @interface NonNull { }
// FILE: Db.java
import androidx.annotation.NonNull;
public class Db { public String one(@NonNull Object... a) { return "one"; } }
// FILE: Main.kt
class U : Db() { override fun one(a: Array<out Any>?) = "k" }
fun main() { println((U() as Db).one("a")) }
