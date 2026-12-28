// CASE: sources
// FILE: p/J.java
package p;

import java.lang.annotation.*;
import java.util.Map;

@Retention(RetentionPolicy.RUNTIME)
public @interface J {
    String value();
    Class<?> k() default String.class;
    Class<?> prim() default int.class;
    Class<?> v() default void.class;
    Class<?> arr() default Map.Entry[][].class;
    Class<?> fq() default java.util.List.class;
    Class<?>[] ks() default {String.class, long.class};
    Class<?>[] one() default Object.class;
    Inner in() default @Inner(value = 1 + 2, s = "z");
    Inner[] ins() default {@Inner(1), @Inner(2)};
    Mark m() default @Mark;
    @interface Mark {}
}
// FILE: p/Inner.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface Inner {
    int value();
    String s() default "d";
    Class<?> c() default Inner.class;
    int[] a() default {4, 5};
}
// FILE: p/V.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface V {
    String[] value() default {"a", "b"};
    Nest n() default @Nest(in = @Inner(9));
    @interface Nest {
        Inner in() default @Inner(8);
        Class<?> c() default Nest.class;
    }
}
// FILE: Main.kt
import p.*
import kotlin.reflect.KClass

@J("x") class T
@Inner(1) class T2
@V class T3
annotation class S(val i: Inner = Inner(3), val n: V.Nest = V.Nest(), val k: KClass<*> = Int::class)

fun main() {
    val j = J("x")
    println(j)
    println(j.v)
    println(j.ks.toList())
    println(Inner(1) == T2::class.java.getAnnotation(Inner::class.java))
    println(Inner(1).hashCode() == T2::class.java.getAnnotation(Inner::class.java).hashCode())
    println(V())
    println(V() == T3::class.java.getAnnotation(V::class.java))
    println(V.Nest())
    println(S())
}
// CASE: class path
// FILE: lib/p/J.java
package p;

import java.lang.annotation.*;
import java.util.Map;

@Retention(RetentionPolicy.RUNTIME)
public @interface J {
    String value();
    Class<?> k() default String.class;
    Class<?> prim() default int.class;
    Class<?> v() default void.class;
    Class<?> arr() default Map.Entry[][].class;
    Class<?> fq() default java.util.List.class;
    Class<?>[] ks() default {String.class, long.class};
    Class<?>[] one() default Object.class;
    Inner in() default @Inner(value = 1 + 2, s = "z");
    Inner[] ins() default {@Inner(1), @Inner(2)};
    Mark m() default @Mark;
    @interface Mark {}
}
// FILE: lib/p/Inner.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface Inner {
    int value();
    String s() default "d";
    Class<?> c() default Inner.class;
    int[] a() default {4, 5};
}
// FILE: lib/p/V.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface V {
    String[] value() default {"a", "b"};
    Nest n() default @Nest(in = @Inner(9));
    @interface Nest {
        Inner in() default @Inner(8);
        Class<?> c() default Nest.class;
    }
}
// FILE: Main.kt
import p.*
import kotlin.reflect.KClass

@J("x") class T
@Inner(1) class T2
@V class T3
annotation class S(val i: Inner = Inner(3), val n: V.Nest = V.Nest(), val k: KClass<*> = Int::class)

fun main() {
    val j = J("x")
    println(j)
    println(j.v)
    println(j.ks.toList())
    println(Inner(1) == T2::class.java.getAnnotation(Inner::class.java))
    println(Inner(1).hashCode() == T2::class.java.getAnnotation(Inner::class.java).hashCode())
    println(V())
    println(V() == T3::class.java.getAnnotation(V::class.java))
    println(V.Nest())
    println(S())
}
// CASE: of a library's annotation
// FILE: lib/p/J.java
package p;

import java.lang.annotation.*;
import java.util.Map;

@Retention(RetentionPolicy.RUNTIME)
public @interface J {
    String value();
    Class<?> k() default String.class;
    Class<?> prim() default int.class;
    Class<?> v() default void.class;
    Class<?> arr() default Map.Entry[][].class;
    Class<?> fq() default java.util.List.class;
    Class<?>[] ks() default {String.class, long.class};
    Class<?>[] one() default Object.class;
    Inner in() default @Inner(value = 1 + 2, s = "z");
    Inner[] ins() default {@Inner(1), @Inner(2)};
    Mark m() default @Mark;
    @interface Mark {}
}
// FILE: lib/p/Inner.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface Inner {
    int value();
    String s() default "d";
    Class<?> c() default Inner.class;
    int[] a() default {4, 5};
}
// FILE: lib/p/V.java
package p;

import java.lang.annotation.*;

@Retention(RetentionPolicy.RUNTIME)
public @interface V {
    String[] value() default {"a", "b"};
    Nest n() default @Nest(in = @Inner(9));
    @interface Nest {
        Inner in() default @Inner(8);
        Class<?> c() default Nest.class;
    }
}
// FILE: lib/ka.kt
package lib

import p.*

annotation class KA(val x: Int, val i: Inner = Inner(3), val a: Array<Inner> = [Inner(1), Inner(2, s = "q")])
// FILE: Main.kt
import lib.*

@KA(1) class T

fun main() {
    println(KA(1))
    println(KA(1) == T::class.java.getAnnotation(KA::class.java))
}
// CASE: a Kotlin annotation
// UNSUPPORTED: omitting arguments of an annotation of the program's Java sources is not supported: pass k
// FILE: Q.java
public @interface Q {
    K k() default @K(x = 1);
}
// FILE: Main.kt
annotation class K(val x: Int)
val j = Q()
