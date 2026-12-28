// CASE: unbounded
// NAMES:
// FILE: JavaHelper.java
public interface JavaHelper {
    static <E1> InterfaceA<E1> createInterfaceA() { return null; }
}
// FILE: Main.kt
interface InterfaceA<AT>
interface InterfaceB<BT>
fun <E1> createInterfaceAKotlin(): InterfaceA<E1> = TODO()
fun <E2 : Enum<E2>> defaultB(): InterfaceB<E2> = TODO()
fun <R> funA(intA: InterfaceA<R>, intB: InterfaceB<R>) {}
fun <E3 : Enum<E3>> funB() {
    funA(createInterfaceAKotlin(), defaultB())
    funA(JavaHelper.createInterfaceA(), defaultB())
    funA<E3>(createInterfaceAKotlin(), defaultB())
    funA<E3>(JavaHelper.createInterfaceA(), defaultB())
}
// CASE: bounded
// NAMES:
// FILE: JavaHelper.java
public interface JavaHelper {
    static <E extends InterfaceC> InterfaceA<E> createInterfaceA() { return null; }
}
// FILE: Main.kt
interface InterfaceB<E> {
    companion object {
        fun <E : Enum<E>> default() = object : InterfaceB<E> {}
    }
}
interface InterfaceA<T>
interface InterfaceC
fun <E : InterfaceC> createInterfaceAKotlin(): InterfaceA<E> = TODO()
fun <E : Any> funA(intA: InterfaceA<E>, intB: InterfaceB<E>) {}
fun <E> funB() where E : Enum<E>, E : InterfaceC {
    funA(JavaHelper.createInterfaceA(), InterfaceB.default())
    funA<E>(JavaHelper.createInterfaceA(), InterfaceB.default())
    funA(createInterfaceAKotlin(), InterfaceB.default())
    funA<E>(createInterfaceAKotlin(), InterfaceB.default())
}
