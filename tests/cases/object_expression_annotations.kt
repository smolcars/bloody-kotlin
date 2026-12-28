@Retention(AnnotationRetention.RUNTIME) annotation class Seen(val x: Int = 0)
@Retention(AnnotationRetention.SOURCE) annotation class Source
@Retention(AnnotationRetention.BINARY) annotation class Binary
@Target(AnnotationTarget.CLASS) @Retention(AnnotationRetention.RUNTIME) annotation class OnClass
@Target(AnnotationTarget.EXPRESSION) @Retention(AnnotationRetention.SOURCE) annotation class OnExpression
@Retention(AnnotationRetention.RUNTIME) @Repeatable annotation class Many(val name: String)

interface Named { fun name(): String }

val top = @Seen(1) object : Named { override fun name() = "top" }
fun returned(): Any = @Seen(2) @Binary @Source object {}
fun inParentheses(): Any = (@Seen(3) object {})
fun aroundParentheses(): Any = @Seen(4) (object {})
fun onClass(): Any { val x = @OnClass object {}; return x }
fun onExpression(): Any { val x = @OnExpression object {}; return x }
fun repeated(): Any = @Many("a") @Many("b") object {}
fun nested(): List<Any> {
    val outer = @Seen object { val inner: Any = @Seen(5) object {} }
    return listOf(outer, outer.inner)
}
inline fun inlined(crossinline name: () -> String): Named = @Seen(6) object : Named { override fun name() = name() }
fun inLambda(): Any = run { @Seen(7) object {} }

fun plain(): Any = object {}

fun show(x: Any) {
    println(x.javaClass.annotations.filter { it !is Metadata }.map { it.toString() }.sorted())
    // Reflection doesn't see binary annotations.
    val file = x.javaClass.getResourceAsStream("/" + x.javaClass.name + ".class")!!.readBytes().toString(Charsets.ISO_8859_1)
    println("binary: ${"LBinary;" in file}, source: ${"LSource;" in file}, in metadata: ${isAnnotatedInMetadata(x)}")
}

// The class follows a table of strings with its length, and starts with its flags.
fun isAnnotatedInMetadata(x: Any): Boolean {
    val data = x.javaClass.getAnnotation(Metadata::class.java).data1.joinToString("")
    val start = 2 + data[1].code
    check(data[0].code == 0 && data[1].code < 128 && data[start].code == 8) { "unexpected metadata" }
    return data[start + 1].code and 1 == 1
}

fun main() {
    show(top)
    show(returned())
    show(inParentheses())
    show(aroundParentheses())
    show(onClass())
    show(onExpression())
    show(repeated())
    nested().forEach(::show)
    show(inlined { "x" })
    show(inLambda())
    show(plain())
}
