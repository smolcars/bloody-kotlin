// REJECT: public-API inline function cannot access non-public-API function 'secret'
// FILE: list/Holder.java
package list;
public class Holder {
    String secret() { return "secret"; }
}
// FILE: list/Main.kt
package list

// The copies of an inline function are in other packages too.
inline fun reveal(holder: Holder) = holder.secret()

fun main() {
    println(reveal(Holder()))
}
