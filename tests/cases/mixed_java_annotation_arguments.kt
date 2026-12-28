// In another annotation, a Java annotation takes its arguments like a Kotlin one. `N(y = 1, 2)` set `x` to 2.
// CASE: refused
// NAMES:
// FILE: J.java
public @interface J { String[] value() default {}; int n() default 0; int m() default 0; }
// FILE: N.java
public @interface N { int x() default 0; int y() default 0; }
// FILE: Main.kt
annotation class OfJ(val j: J)
annotation class OfN(val n: N, val others: Array<N> = [])

@OfJ(J(n = 1, "b")) class BeforeValue
@OfJ(J("a", n = 1, "b")) class AroundName
@OfN(N(y = 1, 2)) class First
@OfN(N(), others = [N(y = 1, 2)]) class InArray
// CASE: accepted
// FILE: N.java
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface N { int x() default 0; int y() default 0; }
// FILE: P.java
import java.lang.annotation.*;
@Retention(RetentionPolicy.RUNTIME)
public @interface P { String value(); int n() default 0; }
// FILE: Main.kt
annotation class OfN(val n: N)
annotation class OfP(val p: P)

@OfN(N(x = 1, 2)) class First
@OfP(P(value = "b", 1)) class AfterValue

fun main() {
    First::class.java.getAnnotation(OfN::class.java).n.run { println("$x $y") }
    AfterValue::class.java.getAnnotation(OfP::class.java).p.run { println("$value $n") }
}
