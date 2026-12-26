// The type arguments of the class that declares an extension are a part of its
// receiver's type: Error of a List<Box<Error, A>> is a String in a Binder<String>.
class Box<out E, out A>(val e: E, val a: A)

interface Binder<Error> {
    fun <A> Iterable<Box<Error, A>>.bindAll(): String = "iterable"
    fun <A> List<Box<Error, A>>.bindAll(): String = "list"
    fun <A> Iterable<Box<Error, A>>.first(f: (A) -> String): String = f(iterator().next().a)
}

object StringBinder : Binder<String>

fun <Error, A> List<Box<Error, A>>.viaWith(b: Binder<Error>): String = with(b) { bindAll() }
fun List<Box<String, Int>>.known(b: Binder<String>): String = b.run { bindAll() + this@known.first { "$it" } }

fun main() {
    val boxes = listOf(Box("e", 1))
    println(boxes.viaWith(StringBinder))
    println(boxes.known(StringBinder))
    with(StringBinder) { println(boxes.toSet().bindAll()) }
}
