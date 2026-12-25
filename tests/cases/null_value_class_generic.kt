import java.lang.reflect.Proxy
interface C { fun f(a: Long): Result<Unit>; fun <T> h(t: T): T }
fun <T> w(t: T): String = if (t == null) "null" else "value"
fun main() { val c = Proxy.newProxyInstance(C::class.java.classLoader, arrayOf(C::class.java)) { _, _, _ -> null } as C
  println(runCatching { w(c.h(Result.success(1))) }) }
