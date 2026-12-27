// Several annotations in one pair of brackets, with and without a target.
@file:[First Second]
@file:JvmName("MainKt")

@Target(AnnotationTarget.FILE, AnnotationTarget.CLASS, AnnotationTarget.VALUE_PARAMETER)
@Retention(AnnotationRetention.RUNTIME)
annotation class First

@Target(AnnotationTarget.FILE, AnnotationTarget.CLASS, AnnotationTarget.VALUE_PARAMETER, AnnotationTarget.PROPERTY_GETTER)
@Retention(AnnotationRetention.RUNTIME)
annotation class Second

@[First Second]
class Marked(@param:[First Second] val both: Int, @[First] @Second val one: Int, @get:[Second] val getter: Int)

fun names(annotations: Array<Annotation>) = annotations.map { it.annotationClass.java.simpleName }.filter { it != "Metadata" && it != "JvmName" }

fun main() {
    println(names(Class.forName("MainKt").annotations))
    val marked = Marked::class.java
    println(names(marked.annotations))
    for (annotations in marked.constructors.single().parameterAnnotations) println(names(annotations))
    for (name in listOf("getBoth", "getOne", "getGetter")) println(names(marked.getMethod(name).annotations))
}
