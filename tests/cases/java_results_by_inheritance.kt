// What the methods that a Java method overrides, directly or in the class that inherits it, say of its result: whether it can be null.
// FILE: Shared.kt
interface G<T> { fun h(): T?; fun i(): T }
interface S { fun f(): String; fun l(): List<String> }
interface N { fun f(): String?; fun l(): List<String>? }
abstract class A1 : JB(), S
abstract class A2 : JB(), N
interface A3 : JI, S
interface A4 : JI, N
interface A5 : N, JI
interface A6 : S, JI
abstract class A7 : JBNS()
abstract class A8 : JBON()
interface A9 : JI, N, S
abstract class B1 : JG0<String>(), G<String>
abstract class B2 : JG1<String>()
abstract class B3 : JH1()
abstract class B4 : JH0()
abstract class B5 : A2()
class Given(x: JN) : JN by x
interface OfJN : JN
abstract class OfBase : JB(), JN
interface Three : A4
fun take(n: Int?) {}
// FILE: org/jetbrains/annotations/Nullable.java
package org.jetbrains.annotations;
public @interface Nullable {}
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;
public @interface NotNull {}
// FILE: JB.java
import java.util.*; public abstract class JB { public String f(){return null;} public List<String> l(){return null;} }
// FILE: JBN.java
import org.jetbrains.annotations.*; public abstract class JBN { public @Nullable String f(){return null;} }
// FILE: JBNS.java
public abstract class JBNS extends JBN implements S { }
// FILE: JBO.java
import org.jetbrains.annotations.*; public abstract class JBO { public @NotNull String f(){return null;} }
// FILE: JBON.java
public abstract class JBON extends JBO implements N { }
// FILE: JBS.java
public abstract class JBS extends JB implements S { }
// FILE: JG0.java
public abstract class JG0<T> { public T h(){return null;} public T i(){return null;} }
// FILE: JG1.java
public abstract class JG1<T> implements G<T> { public T h(){return null;} public T i(){return null;} }
// FILE: JH0.java
public abstract class JH0 extends JG0<String> implements G<String> { }
// FILE: JH1.java
public abstract class JH1 extends JG1<String> { }
// FILE: JI.java
import java.util.*; public interface JI { String f(); List<String> l(); }
// FILE: JN.java
public interface JN extends JI, N { }
// FILE: JS.java
public interface JS extends JI, S { }
// FILE: M0.java
import org.jetbrains.annotations.*; public class M0 { public @NotNull String a(){return null;} public void q(@NotNull String x){} }
// FILE: M1.java
import org.jetbrains.annotations.*; public class M1 extends M0 { public @Nullable String a(){return null;} public void q(@Nullable String x){} }
// FILE: M2.java
import org.jetbrains.annotations.*; public class M2 extends M1 { public @Nullable String a(){return null;} public void q(@Nullable String x){} }
// FILE: M3.java
public class M3 extends M2 { public String a(){return null;} public void q(String x){} }
// CASE: results that can be null
// NAMES:
// FILE: Main.kt
fun use(js: JS, jn: JN, jbs: JBS, jh1: JH1, jh0: JH0, jbns: JBNS, jbon: JBON, a1: A1, a2: A2, a3: A3, a4: A4, a5: A5, a6: A6, a7: A7, a8: A8, a9: A9, b1: B1, b2: B2, b3: B3, b4: B4, b5: B5, given: Given, ofJN: OfJN, ofBase: OfBase, three: Three) {
    take(js.f().length)
    take(jn.f().length)
    take(jbs.f().length)
    take(jh1.h().length)
    take(jh1.i().length)
    take(jh0.h().length)
    take(jh0.i().length)
    take(jbns.f().length)
    take(jbon.f().length)
    take(a1.f().length)
    take(a2.f().length)
    take(a3.f().length)
    take(a4.f().length)
    take(a5.f().length)
    take(a6.f().length)
    take(a7.f().length)
    take(a8.f().length)
    take(a9.f().length)
    take(b1.h().length)
    take(b1.i().length)
    take(b2.h().length)
    take(b2.i().length)
    take(b3.h().length)
    take(b3.i().length)
    take(b4.h().length)
    take(b4.i().length)
    take(b5.f().length)
    take(js.l().size)
    take(jn.l().size)
    take(jbs.l().size)
    take(a1.l().size)
    take(a2.l().size)
    take(a3.l().size)
    take(a4.l().size)
    take(M1().a().length)
    take(M2().a().length)
    take(M3().a().length)
    take(given.f().length)
    take(ofJN.f().length)
    take(ofBase.f().length)
    take(three.f().length)
}
fun main() {}
// CASE: results that can't be null
// NAMES:
// FILE: Main.kt
fun use(js: JS, jn: JN, jbs: JBS, jh1: JH1, jh0: JH0, jbns: JBNS, jbon: JBON, a1: A1, a2: A2, a3: A3, a4: A4, a5: A5, a6: A6, a7: A7, a8: A8, a9: A9, b1: B1, b2: B2, b3: B3, b4: B4, b5: B5, given: Given, ofJN: OfJN, ofBase: OfBase, three: Three) {
    take(js.f()?.length)
    take(jn.f()?.length)
    take(jbs.f()?.length)
    take(jh1.h()?.length)
    take(jh1.i()?.length)
    take(jh0.h()?.length)
    take(jh0.i()?.length)
    take(jbns.f()?.length)
    take(jbon.f()?.length)
    take(a1.f()?.length)
    take(a2.f()?.length)
    take(a3.f()?.length)
    take(a4.f()?.length)
    take(a5.f()?.length)
    take(a6.f()?.length)
    take(a7.f()?.length)
    take(a8.f()?.length)
    take(a9.f()?.length)
    take(b1.h()?.length)
    take(b1.i()?.length)
    take(b2.h()?.length)
    take(b2.i()?.length)
    take(b3.h()?.length)
    take(b3.i()?.length)
    take(b4.h()?.length)
    take(b4.i()?.length)
    take(b5.f()?.length)
    take(js.l()?.size)
    take(jn.l()?.size)
    take(jbs.l()?.size)
    take(a1.l()?.size)
    take(a2.l()?.size)
    take(a3.l()?.size)
    take(a4.l()?.size)
    take(M1().a()?.length)
    take(M2().a()?.length)
    take(M3().a()?.length)
    take(given.f()?.length)
    take(ofJN.f()?.length)
    take(ofBase.f()?.length)
    take(three.f()?.length)
    M1().q(null)
    M2().q(null)
    M3().q(null)
}
fun main() {}
