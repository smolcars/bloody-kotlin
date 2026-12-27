import l.*
import kotlin.reflect.KClass

// Repeated annotations are wrapped in the container their class file declares.
@Starter(String::class, name = "a")
@Starter(Int::class, name = "b")
@Starter(Long::class)
class Three
@Starter(Int::class) class One
@Many("x") @Many("y") class Two { @Many("f") @Many("g") fun f() {} }
@Own(1) @Own(2) class Mine
@Repeatable @Retention(AnnotationRetention.RUNTIME) annotation class Own(val n: Int)
@Bin(1) @Bin(2) class B
@Src(1) @Src(2) class S
@Jav("1") @Jav("2") class J
@Low("1") @Low("2") class K
fun main() {
    for (c in listOf(Three::class, One::class, Two::class, Mine::class, B::class, S::class, J::class, K::class)) {
        println(c.java.annotations.filter { it.annotationClass.simpleName != "Metadata" })
    }
    println(Three::class.java.getAnnotationsByType(Starter::class.java).map { it.name })
    println(Two::class.java.getMethod("f").annotations.toList())
}
// FILE: lib/L.kt
package l
import kotlin.reflect.KClass
@Target(AnnotationTarget.CLASS) @Retention(AnnotationRetention.RUNTIME) @Repeatable
annotation class Starter(val type: KClass<*>, val name: String = "")
@Repeatable annotation class Many(val s: String)
@Repeatable @Retention(AnnotationRetention.BINARY) annotation class Bin(val n: Int)
@Repeatable @Retention(AnnotationRetention.SOURCE) annotation class Src(val n: Int)
// FILE: lib/Jav.java
package l;
import java.lang.annotation.*;
@Repeatable(Jav.List.class) @Retention(RetentionPolicy.RUNTIME)
public @interface Jav { String value(); @Retention(RetentionPolicy.RUNTIME) @interface List { Jav[] value(); } }
// FILE: lib/Low.java
package l;
import java.lang.annotation.*;
@Repeatable(Low.List.class) @Retention(RetentionPolicy.CLASS)
public @interface Low { String value(); @Retention(RetentionPolicy.RUNTIME) @interface List { Low[] value(); } }
