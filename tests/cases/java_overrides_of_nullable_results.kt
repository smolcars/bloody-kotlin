// FILE: K.kt
interface K<T> { fun a(): String?; fun b(): Any?; fun c(): T?; fun d(): T; fun e(): List<String>?; fun f(x: Int): Int?; val g: String?; fun h(): Array<String>?; fun i(): String; suspend fun j(): String?; fun k(x: String?): String?; fun l(x: T): T? }
abstract class A { abstract fun a(): String?; open fun b(): Any? = null; protected abstract fun c(): String? }
interface M : K<String> { override fun c(): String }
interface R { fun a(): String?; fun e(): List<String>?; fun f(): Int?; fun i(): String }
interface Nullables : Of<String?>
interface Of<T> { fun d(): T }
interface OnlyA { fun a(): String? }
interface SureA { fun a(): String }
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
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: org/jspecify/annotations/NullMarked.java
package org.jspecify.annotations;
public @interface NullMarked {}
// FILE: Sure.java
import java.util.*;
import org.jetbrains.annotations.*;
public class Sure implements R { public @NotNull String a() { return "a"; } public @NotNull List<String> e() { return List.of("e"); } public @NotNull Integer f() { return 1; } public @Nullable String i() { return "i"; } }
// FILE: Marked.java
import java.util.*;
import org.jspecify.annotations.NullMarked;
@NullMarked public class Marked implements R { public String a() { return "a"; } public List<String> e() { return List.of("e"); } public Integer f() { return 1; } public String i() { return "i"; } }
// FILE: BelowSure.java
import java.util.*;
public class BelowSure extends Sure { public String a() { return "a"; } public List<String> e() { return List.of("e"); } public Integer f() { return 1; } public String i() { return "i"; } }
// FILE: BelowMarked.java
import java.util.*;
public class BelowMarked extends Marked { public String a() { return "a"; } public List<String> e() { return List.of("e"); } public Integer f() { return 1; } }
// FILE: Given.java
public class Given implements Nullables { public String d() { return null; } }
// FILE: Base.java
public class Base { public String a() { return null; } }
// FILE: Named.java
public class Named extends Base implements OnlyA {}
// FILE: JavaA.java
public interface JavaA extends OnlyA { String a(); }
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
class ByJava(x: JavaA) : JavaA by x
fun others(a: Given, b: Named, c: ByJava, d: JavaA) {
    a.d().length
    b.a().length
    c.a().length
    d.a().length
}
abstract class Both : JA2(), SureA
fun main() {}
// FILE: JA2.java
public abstract class JA2 implements OnlyA { public String a() { return null; } }
// CASE: results that aren't null below nullable ones
// FILE: Main.kt
class Own : BelowMarked() { override fun a() = super.a() }
fun main() {
    println(Sure().a().length + Sure().e().size + Sure().f() + Sure().i().length)
    println(Marked().a().length + Marked().e().size + Marked().f() + Marked().i().length)
    println(BelowSure().a().length + BelowSure().e().size + BelowSure().f() + BelowSure().i().length)
    println(BelowMarked().a().length + BelowMarked().e().size + BelowMarked().f())
    val s: String = BelowMarked().a()
    val l: List<String> = BelowSure().e()
    for (x in BelowMarked().e()) println(x.length)
    println("$s $l ${Own().a().length}")
}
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
// CASE: null-unmarked code below null-marked code
// MESSAGES
// FILE: org/jspecify/annotations/NullUnmarked.java
package org.jspecify.annotations;
public @interface NullUnmarked {}
// FILE: Names.java
import org.jspecify.annotations.NullMarked;
@NullMarked public interface Names { String name(); String other(); void take(String x); }
// FILE: Unmarked.java
import org.jspecify.annotations.NullUnmarked;
@NullUnmarked public class Unmarked implements Names { public String name() { return null; } public String other() { return null; } public void take(String x) {} }
// FILE: Partly.java
import org.jspecify.annotations.NullUnmarked;
public class Partly implements Names { @NullUnmarked public String name() { return null; } public String other() { return ""; } public void take(String x) {} }
// FILE: Main.kt
fun main() {
    println("${Unmarked().name()?.length} ${Unmarked().other()?.length}")
    Unmarked().take(null)
    println(Partly().name()?.length)
    println(Partly().other()?.length)
}
