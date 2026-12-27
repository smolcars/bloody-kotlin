// FILE: lib/Since.kt
package lib

@Repeatable
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION, AnnotationTarget.PROPERTY_GETTER, AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.FIELD)
@MustBeDocumented
annotation class Since(val version: String, val status: Status = Status.STABLE) {
    enum class Status { STABLE, EXPERIMENTAL }
}

@Since("1") @Since("2", Since.Status.EXPERIMENTAL) class InLibrary
// FILE: Main.kt
import lib.InLibrary
import lib.Since

@Repeatable annotation class Tag(val name: String)

@Repeatable @Retention(AnnotationRetention.BINARY) annotation class Binary(val n: Int)

@Repeatable @Retention(AnnotationRetention.SOURCE) annotation class Source(val n: Int)

@JvmRepeatable(Named.Many::class) annotation class Named(val n: Int) {
    annotation class Many(val value: Array<Named>)
}

@Tag("a") @Since("1") @Tag("b") @Binary(1) @Binary(2) @Source(1) @Source(2)
class Several {
    @Tag("m") @Tag("n") fun function(@Since("p") @Since("q") parameter: Int) = parameter
    @get:Tag("g") @get:Tag("h") val property = 1
    @field:Since("f") @field:Since("g") val field = 1
}

@Tag("once") class Once

@Named(1) @Named(2) class ByName

fun main() {
    val c = Several::class.java
    println(c.annotations.map { it.annotationClass.java.name })
    println(c.getAnnotationsByType(Tag::class.java).map { it.name })
    println(c.getAnnotationsByType(Since::class.java).map { it.version })
    println(InLibrary::class.java.getAnnotationsByType(Since::class.java).map { it.version to it.status })
    val function = c.getMethod("function", Int::class.java)
    println(function.getAnnotationsByType(Tag::class.java).map { it.name })
    println(function.parameters[0].getAnnotationsByType(Since::class.java).map { it.version })
    println(c.getMethod("getProperty").getAnnotationsByType(Tag::class.java).map { it.name })
    println(c.getDeclaredField("field").getAnnotationsByType(Since::class.java).map { it.version })
    println(Once::class.java.annotations.map { it.annotationClass.java.name })
    println(ByName::class.java.getAnnotationsByType(Named::class.java).map { it.n })
    for (a in listOf(Tag::class.java, Since::class.java, Binary::class.java, Source::class.java, Named::class.java)) {
        println(a.name + " " + a.annotations.map { it.annotationClass.java.name }.sorted())
        for (n in a.declaredClasses.sortedBy { it.name })
            println("  ${n.name} ${n.modifiers} ${n.isSynthetic} ${n.annotations.filter { it !is Metadata }.map { it.toString() }.sorted()} ${n.declaredMethods.filter { !it.isSynthetic }.map { it.toString() }.sorted()}")
    }
}
