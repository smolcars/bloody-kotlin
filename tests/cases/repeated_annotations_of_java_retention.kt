// The generated container of a repeatable annotation class has the retention of its
// @Retention, not that of Java's.
import java.lang.annotation.RetentionPolicy
@Repeatable @java.lang.annotation.Retention(RetentionPolicy.CLASS) annotation class T1(val n: Int)
@Repeatable @java.lang.annotation.Retention(RetentionPolicy.RUNTIME) annotation class T2(val n: Int)
@Repeatable @java.lang.annotation.Retention(RetentionPolicy.SOURCE) annotation class T3(val n: Int)
@Repeatable @Retention(AnnotationRetention.BINARY) annotation class T4(val n: Int)
@Repeatable @Retention(AnnotationRetention.RUNTIME) @java.lang.annotation.Retention(RetentionPolicy.CLASS) annotation class T5(val n: Int)
@Repeatable @Retention(AnnotationRetention.BINARY) @java.lang.annotation.Retention(RetentionPolicy.RUNTIME) annotation class T6(val n: Int)
@Repeatable @java.lang.annotation.Target(java.lang.annotation.ElementType.TYPE) annotation class T7(val n: Int)
@Repeatable @Retention(AnnotationRetention.SOURCE) annotation class T8(val n: Int)
@T1(1) @T1(2) @T2(1) @T2(2) @T4(1) @T4(2) @T5(1) @T5(2) @T6(1) @T6(2) @T7(1) @T7(2) @T8(1) @T8(2) class A
fun main() {
    println(A::class.java.annotations.filter { it !is Metadata })
    for (k in listOf(T1::class, T2::class, T3::class, T4::class, T5::class, T6::class, T7::class, T8::class)) {
        println(k.java.annotations.filter { it !is Metadata })
        println(runCatching { Class.forName(k.java.name + "\$Container").annotations.filter { it !is Metadata } }.getOrNull())
    }
}
