// The class of a lambda for a `fun interface` with `DefaultImpls` takes the box of a `Result` where its method is the erased one, also outside of inline code.
// OPTIONS: -jvm-target 9 -jvm-default=disable
// LIBRARY OPTIONS: -jvm-target 9 -jvm-default=disable
// FILE: lib/Lib.kt
package l
@JvmInline value class V(val s: String)
fun interface A<T> { fun go(t: T): String; fun other() = 0 }
fun interface B<T, R> { fun go(t: T): R; fun other() = 0 }
// FILE: Main.kt
import l.*
inline fun cr(crossinline block: () -> String) = block()
fun main() { val r = Result.success("ok"); val v = V("v")
  println(cr { A<Result<String>> { "1=${it as Any}" }.go(r) }); println(A<Result<String>> { "2=${it as Any}" }.go(r)); println(cr { B<Result<String>, String> { "3=${it as Any}" }.go(r) }); println(B<Result<String>, String> { "4=${it as Any}" }.go(r))
  println(cr { A<V> { "5=${it as Any}" }.go(v) }); println(A<V> { "6=${it as Any}" }.go(v)); println(B<Result<String>, Any> { "7=${it as Any}" }.go(r)) }
