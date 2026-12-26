// The value of a builder's variable and a contravariant type of it, each as it
// is or from Java: the common type of the two is found with either platform type.
// FILE: J.java
class J {
    static <T> T same(T x) { return x; }
}
// FILE: Main.kt
class In<in K>(val name: String)

class Scope<R> {
    val seen = mutableListOf<R>()
    fun emit(r: R) { seen += r }
    fun get(): R = seen.last()
    fun getIn(): In<R> = In("in" + seen.size)
}

fun <R> build(block: Scope<R>.() -> Unit): Scope<R> = Scope<R>().apply(block)
fun <R> build2(block: Scope<R>.() -> Unit): Scope<R> = Scope<R>().apply(block)

fun <U> id(x: U): U? = x
fun <E> plain(x: E, y: In<E>): String = "$x ${y.name}"
fun <E> nullableIn(x: E, y: In<E?>): String = "$x ${y.name}"
fun <E> bothNullable(x: E?, y: In<E?>): String = "$x ${y.name}"
fun <E> nullableValue(x: E?, y: In<E>): String = "$x ${y.name}"

fun main() {
    val outer = build {
        emit("a")
        println(plain(get(), getIn()))
        println(plain(get(), J.same(getIn())))
        println(plain(J.same(get()), J.same(getIn())))
        println(plain(J.same(get()), getIn()))
        println(nullableValue(J.same(get()), J.same(getIn())))
        println(nullableValue(id(J.same(get())), getIn()))
        val inner = build2 {
            emit(1)
            println(plain(this@build.get(), getIn()))
            println(plain(get(), J.same(this@build.getIn())))
            println(plain(J.same(this@build.get()), J.same(getIn())))
            println(plain(J.same(get()), this@build.getIn()))
            println(nullableIn(get(), J.same(this@build.getIn())))
            println(bothNullable(J.same(this@build.get()), J.same(getIn())))
            println(nullableValue(J.same(get()), this@build.getIn()))
            println(nullableValue(id(J.same(this@build.get())), getIn()))
        }
        println(inner.seen)
    }
    println(outer.seen)
    val nullable = build {
        emit(if (outer.seen.size == 1) "b" else null)
        println(nullableIn(J.same(get()), getIn()))
        println(bothNullable(get(), J.same(getIn())))
        println(bothNullable(J.same(get()), J.same(getIn())))
    }
    println(nullable.seen)
}
