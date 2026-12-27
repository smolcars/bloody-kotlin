// @JvmSynthetic, @Throws and @Repeatable are Kotlin's by what they name, not by their spelling.
import java.lang.annotation.ElementType
import java.lang.annotation.Target as JTarget
import kotlin.annotation.Repeatable as Many
import kotlin.jvm.JvmSynthetic as Hide
import kotlin.jvm.Throws as Fails
@Target(AnnotationTarget.PROPERTY_GETTER) annotation class JvmSynthetic
class Host {
    companion object {
        @JvmStatic @get:JvmSynthetic val visible = 1
        @JvmStatic @get:Hide val hidden = 2
    }
}
annotation class Throws(vararg val xs: kotlin.reflect.KClass<out Throwable>)
annotation class Repeatable
@Repeatable annotation class Once(val n: Int)
@Many annotation class Often(val n: Int)
@Many @Target(AnnotationTarget.CLASS) @JTarget(ElementType.TYPE) annotation class Both(val n: Int)
@JvmInline value class V(val x: Int)
class T @Fails(Exception::class) @JvmOverloads constructor(val v: V = V(1), val y: Int = 2) {
    @Throws(Exception::class) fun fake() {}
    @get:Throws(Exception::class) val fakeToo get() = 1
    @Fails(Exception::class) fun real() {}
    @Throws(Exception::class) @Fails(Exception::class) fun realToo() {}
}
@Often(1) @Often(2) @Both(1) @Both(2) class R
fun main() {
    for (m in T::class.java.declaredMethods.sortedBy { it.name }) println(m.toGenericString())
    for (c in T::class.java.declaredConstructors.map { it.toGenericString() }.sorted()) println(c)
    println(R::class.java.annotations.filter { it !is Metadata })
    for (k in listOf(Once::class, Often::class, Both::class)) {
        println("${k.java.annotations.filter { it !is Metadata }} ${k.java.declaredClasses.map { it.annotations.filter { it !is Metadata } }}")
    }
    for (c in listOf(Host::class.java, Host.Companion::class.java))
        for (m in c.declaredMethods.filter { it.name == "getVisible" || it.name == "getHidden" }.sortedBy { it.name })
            println("${c.name} ${m.name} ${m.isSynthetic} ${m.annotations.toList()}")
}
