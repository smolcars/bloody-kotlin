// FILE: K.kt
interface K<T> { fun a(): String?; fun b(): Any?; fun c(): T?; fun d(): T; fun e(): List<String>?; fun f(x: Int): Int?; val g: String?; fun h(): Array<String>?; fun i(): String; suspend fun j(): String?; fun k(x: String?): String?; fun l(x: T): T? }
abstract class A { abstract fun a(): String?; open fun b(): Any? = null; protected abstract fun c(): String? }
interface M : K<String> { override fun c(): String }
// FILE: J.java
public class J implements K<String> {
    public String a() { return null; }
    public String b() { return null; }
    public String c() { return null; }
    public String d() { return null; }
    public java.util.List<String> e() { return null; }
    public Integer f(int x) { return null; }
    public String getG() { return null; }
    public String[] h() { return null; }
    public String i() { return ""; }
    public String j(kotlin.coroutines.Continuation<? super String> c) { return null; }
    public String k(String x) { return null; }
    public String l(String x) { return null; }
}
// FILE: JA.java
public class JA extends A { public String a() { return null; } public String b() { return null; } public String c() { return null; } }
// FILE: J2.java
public class J2 extends J { public String a() { return null; } public String i() { return ""; } }
// FILE: JM.java
public abstract class JM implements M { public String c() { return null; } public String a() { return ""; } }
// CASE: nullable results
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// FILE: Main.kt
fun of(j: J) {
    j.a().length
    j.b().length
    j.c().length
    j.d().length
    j.e().size
    println(j.f(1).toLong())
    j.g.length
    j.h().size
    j.i().length
    j.k("").length
    j.l("").length
    val x: String = j.a()
    j.a()?.length
    j.i()?.length
    for (s in j.e()) println(s.length)
}
suspend fun suspended(j: J) { j.j().length }
fun inherited(a: JA, b: J2, c: JM) {
    a.a().length
    a.b().length
    b.a().length
    b.i().length
    b.k("").length
    c.a().length
    c.c().length
}
fun main() {}
// CASE: use of nullable results
// FILE: Main.kt
class Own : J2() { override fun b() = "own" }
fun main() {
    val j = J()
    println("${j.a()} ${j.b()?.length} ${j.c() ?: "none"} ${j.e()?.size} ${j.f(1)?.plus(1)} ${j.g} ${j.h()?.size} ${j.i().length} ${j.k("k")} ${j.l("l")}")
    val n: Int? = j.f(2)
    val k: K<String> = j
    println("$n ${k.a()} ${k.b()} ${k.c()} ${k.f(1)}")
    println("${Own().b()} ${Own().b().length} ${Own().a()} ${JA().a()} ${JA().b()}")
}
