// An annotation as an argument of another one, by its simple and by its full name.
annotation class Inner(val text: String = "none", val numbers: IntArray = [])

@Retention(AnnotationRetention.RUNTIME)
annotation class Outer(val one: Inner, val more: Array<Inner> = [])

@Deprecated(message = "unused", replaceWith = ReplaceWith("bar"))
fun foo() = "1234"

@Deprecated("x", kotlin.ReplaceWith("bar"))
fun bar() = 1

@Outer(Inner("a", [1, 2]), more = [Inner(), Inner(numbers = [3])])
class Marked

fun main() {
    val outer = Marked::class.java.getAnnotation(Outer::class.java)
    println(outer.one.text + outer.one.numbers.toList())
    println(outer.more.map { it.text + it.numbers.toList() })
    for (name in listOf("foo", "bar")) {
        val old = Class.forName("MainKt").getMethod(name).getAnnotation(Deprecated::class.java)
        println(old.message + " " + old.replaceWith.expression)
    }
}
