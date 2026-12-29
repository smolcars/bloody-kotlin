// CASE: overloads for a class of Java and one of Kotlin
import kotlin.reflect.KClass
// OkHttp's Request has such overloads: the captured type of a `Class<out T>` is an `Any`, though a `T` may be null.
class Tags {
    private val tags = LinkedHashMap<KClass<*>, Any>()
    fun <T : Any> tag(type: KClass<T>): T? = type.java.cast(tags[type])
    fun <T> tag(type: Class<out T>): T? = tag(type.kotlin)
    inline fun <reified T : Any> tag(): T? = tag(T::class)
    fun <T : Any> put(type: KClass<T>, tag: T?): Tags {
        if (tag == null) tags.remove(type) else tags[type] = tag
        return this
    }
    fun <T> put(type: Class<in T>, tag: T?): Tags = put(type.kotlin, tag)
    override fun toString() = tags.entries.joinToString { (k, v) -> "${k.java.name}=$v" }
}
fun <T : Any> one(type: KClass<T>): T? = type.java.cast("one")
fun <T> other(type: Class<out T>): T? = one(type.kotlin)
fun <T : Any> named(type: KClass<T>, tag: T?): String = "${type.java.name} $tag"
fun <T> giving(type: Class<in T>, tag: T?) = named(type.kotlin, tag)
// The bound of a class of the program.
class Box<T : Any>(val value: T)
class Open<T>(val value: T)
fun <T : Any> unboxed(box: Box<T>): T = box.value
fun <T : Any> unboxed(open: Open<T>): String = "open ${open.value}"
fun <T> fromOut(box: Box<out T & Any>): T = unboxed(box)
interface Shape { val name: String }
class Square : Shape { override val name = "square" }
class Frame<T : Shape>(val shape: T)
fun <T : Shape> nameOf(frame: Frame<T>, more: Int): String = frame.shape.name + more
fun <T : Shape> nameOf(frame: Frame<T>, more: String): String = frame.shape.name + more
fun ofAny(frame: Frame<out Square>) = nameOf(frame, 1)
fun ofStar(frame: Frame<*>) = nameOf(frame, "!")
fun ofIn(frame: Frame<in Square>) = nameOf(frame, 2)
fun main() {
    val tags = Tags().put(CharSequence::class.java, "a").put(Int::class, 5).put(String::class.java, "b")
    println(tags)
    println(tags.tag(String::class.java))
    println(tags.tag(CharSequence::class.java)?.length)
    println(tags.tag<Int>())
    println(tags.tag(List::class.java))
    println(tags.put(String::class.java, null))
    println(other(String::class.java))
    println(giving(CharSequence::class.java, "x"))
    println(giving<String>(Any::class.java, null))
    println(ofAny(Frame(Square())))
    println(ofStar(Frame(Square())))
    println(ofIn(Frame(Square())))
}
// CASE: within the bounds of the class or of the projection
import kotlin.reflect.KClass
class Box<T : Any>(val value: T)
class Open<T>(var value: T)
class Num<T : Number>(val value: T)
class Sorted<T : Comparable<T>>(val x: T)
fun <T : Any> open(x: Open<T>): T = x.value
fun <T : Any> two(type: KClass<T>): T? = null
fun <T : Any> two(type: Class<T>): String? = null
fun <T : Any> list(type: KClass<T>, all: List<T>): T? = null
fun <T : Any> list(type: Class<T>, all: List<T>): T? = null
fun <T : Any> open2(x: Open<T>): T = x.value
fun <T : Any> open2(x: Box<T>): T = x.value
fun <T : Any> give(type: KClass<T>, t: T): T = t
fun <T : Any> give(type: Class<T>, t: T): T = t
fun <T : Any> kindOf(x: KClass<T>, y: T): Int = 1
fun <T : Any> kindOrNull(x: KClass<T>, y: T?): Int = 1
fun <T : Number> num(x: Open<T>): Int = 1
fun <T : Number> numOf(x: Num<T>): Int = 1
fun <T> any(x: Open<T>): Int = 1
fun <T : Any> boxed(x: Box<T>): Int = 1
fun <T : Comparable<T>> least(x: Open<T>): Int = 1
fun <T : Comparable<T>> sorted(x: Sorted<T>): Int = 2
fun <T : Any> Open<T>.ext(): Int = 2
fun <T : Any> array(x: Array<T>): Int = x.size
fun <T> same(c: Class<T>): Class<T> = c
fun <E : Enum<E>> names(c: Class<E>): Int = c.enumConstants.size
fun <T : Any> of(c: Class<T>): String = c.name
fun <T : CharSequence> chars(c: Class<T>): String = c.name
enum class E { A, B }
fun <T> a(type: Class<in T>, t: T & Any) = kindOf(type.kotlin, t)
fun <T> b(type: Class<in T>, t: T?) = kindOrNull(type.kotlin, t)
fun <T> c(type: Class<in T>, t: T) = kindOrNull(type.kotlin, t)
fun d(x: Open<out Int>, y: Open<out String>, z: Sorted<*>) = least(x) + least(y) + sorted(z)
fun <T> e(x: Box<out T & Any>) = boxed(x)
fun f(x: Box<out Any>, y: Open<out Any?>) = boxed(x) + any(y)
fun g(x: Open<out Number>) = num(x)
fun h(x: Num<in Int>, y: Num<*>) = numOf(x) + numOf(y)
fun <T> i(type: Class<out T>): T & Any = two(type.kotlin)!!
fun <T> j(type: Class<in T>): KClass<in T & Any> = type.kotlin
fun k(y: Class<in Int>): KClass<in Int> = y.kotlin
fun <T> l(x: Class<in T>): Class<in T & Any> = x.kotlin.java
fun <T> m(type: Class<in T>, t: T & Any): Any = give(type.kotlin, t)
fun <T> n(c: Class<out T>): Class<out T & Any> = same(c)
fun <T> s(c: Class<out T>): Class<out T & Any> { val same: Class<out T & Any> = c; return if (same == c) same(c) else same }
fun o(c: Class<out Enum<*>>) = names(c)
fun p(e: Enum<*>) = e.declaringJavaClass
fun q(a: Class<*>, b: Class<out CharSequence>, d: Class<in String>) = of(a) + chars(b) + of(d) + a.kotlin.java.name
fun r(x: Array<out String>) = array(x)
fun main() {
    println(a(Any::class.java, "x") + b(Any::class.java, "x") + c<String>(Any::class.java, "x") + d(Open(1), Open("a"), Sorted("a")))
    println(e<String>(Box("x")) + f(Box(1), Open(null)) + g(Open(2.5)) + h(Num(3), Num(4)) + r(arrayOf("a", "b")))
    println("${j<String>(CharSequence::class.java).java} ${k(Number::class.java).java} ${l<String>(CharSequence::class.java)} ${m<String>(Any::class.java, "m")}")
    println("${n(String::class.java)} ${s(Int::class.java)} ${o(E::class.java)} ${p(E.A)} ${q(String::class.java, String::class.java, String::class.java)}")
}
