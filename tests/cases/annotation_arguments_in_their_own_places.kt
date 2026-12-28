// An argument without a name can follow a named one that is in its own place, also one for a vararg parameter.
@Retention(AnnotationRetention.RUNTIME)
annotation class Size(val width: Int, val height: Int = 0, val depth: Int = 0)
@Retention(AnnotationRetention.RUNTIME)
annotation class Names(vararg val names: String, val count: Int = 0)
@Retention(AnnotationRetention.RUNTIME)
annotation class Labels(val id: Int, vararg val labels: String, val count: Int = 0)
@Retention(AnnotationRetention.RUNTIME)
annotation class Box(val size: Size, val count: Int = 0)

@Size(width = 1, 2) class First
@Size(1, height = 2, 3) class Second
@Size(width = 1, 2, depth = 3) class Between
@Size(depth = 1, width = 2) class NamesOnly
@Names(names = ["a", "b"], 1) class NamedVararg
@Names("a", "b", count = 1) class VarargFirst
@Labels(id = 1, "a", "b") class BeforeVararg
@Labels(id = 1, labels = ["a"], 5) class AroundVararg
@Box(size = Size(width = 5, 6), 7) class Nested
@Deprecated(message = "m", ReplaceWith(expression = "x", "y.z")) class FromLibrary

fun Size.text() = "$width $height $depth"

fun main() {
    for (c in listOf(First::class, Second::class, Between::class, NamesOnly::class)) println(c.java.getAnnotation(Size::class.java).text())
    for (c in listOf(NamedVararg::class, VarargFirst::class)) c.java.getAnnotation(Names::class.java).run { println("${names.toList()} $count") }
    for (c in listOf(BeforeVararg::class, AroundVararg::class)) c.java.getAnnotation(Labels::class.java).run { println("$id ${labels.toList()} $count") }
    Nested::class.java.getAnnotation(Box::class.java).run { println("${size.text()} $count") }
    FromLibrary::class.java.getAnnotation(Deprecated::class.java).run { println("$message ${replaceWith.expression} ${replaceWith.imports.toList()}") }
}
