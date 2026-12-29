// MESSAGES:
// A value from Java of a type parameter may be null, so what is assigned from it is still checked: no "always true".
fun interface Obs<T> { fun on(value: T) }
fun <S> add(s: S, o: Obs<in S>) { o.on(s) }
fun <S> plain(s: S, o: (S) -> Unit) { o(s) }
fun <A, B> kotlinSam(a: A, b: B): Any? {
    var lastA: A? = null
    var lastB: B? = null
    var r: Any? = null
    add(a) {
        lastA = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    add(b) {
        lastB = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    return r
}
fun <A, B> javaSam(a: A, b: B): Any? {
    var lastA: A? = null
    var lastB: B? = null
    var r: Any? = null
    J.add(a) {
        lastA = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    J.add(b) {
        lastB = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    return r
}
fun <A, B> lambdas(a: A, b: B): Any? {
    var lastA: A? = null
    var lastB: B? = null
    var r: Any? = null
    plain(a) {
        lastA = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    plain(b) {
        lastB = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    return r
}
fun strings(a: String?, b: String): Any? {
    var lastA: String? = null
    var lastB: String? = null
    var r: Any? = null
    J.add(a) {
        lastA = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    J.add(b) {
        lastB = it
        if (lastA != null && lastB != null) r = lastA!! to lastB!!
    }
    J.use<String> { if (lastA != null) r = lastA!!.length; if (lastB != null) r = lastB!!.length }
    return r
}
fun checkedFirst(a: String?): Any? {
    var last: String? = null
    var r: Any? = null
    J.add(a) { if (it == null) r = 1; last = it }
    J.add(a) { if (last != null) r = last!!.length }
    return r
}
fun main() {
    println(kotlinSam("a", 1)); println(javaSam("a", 1)); println(lambdas("a", 1)); println(strings("a", "b")); println(checkedFirst("abc"))
}
// FILE: lib/J.java
import java.util.function.Consumer;
public class J {
    public interface Obs<T> { void on(T value); }
    public static <S> void add(S s, Obs<? super S> o) { o.on(s); }
    public static <S> void use(Consumer<S> o) { }
}
