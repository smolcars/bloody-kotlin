// kotlinc puts the error for a cycle in place of the whole supertype, so what else is wrong in that type isn't reported. Errors in other
// types are, and also those in a supertype before the cycle or in an earlier file. With the wrong number of type arguments, a supertype
// is an error from the start, and leads to no cycle.

// CASE: missing_name_in_a_nested_class
// NAMES:
// FILE: Main.kt
open class A :
    B.N()
open class B :
    A() {
    open class N :
        Missing()
}
fun main() { println("ok") }

// CASE: missing_argument
// NAMES:
// FILE: Main.kt
open class A :
    B<Missing>()
open class B<T> :
    A()
fun main() {}

// CASE: missing_name_after_the_cycle
// NAMES:
// FILE: Main.kt
interface I :
    I,
    Missing
fun main() {}

// CASE: missing_name_before_the_cycle
// NAMES:
// FILE: Main.kt
interface I :
    Missing,
    I
fun main() {}

// CASE: missing_argument_in_an_earlier_file
// NAMES:
// FILE: A.kt
open class A :
    B<Missing>()
// FILE: Main.kt
open class B<T> :
    A()
fun main() {}

// CASE: missing_argument_in_the_file_that_closes_it
// NAMES:
// FILE: A.kt
open class B<T> :
    A()
// FILE: Main.kt
open class A :
    B<Missing>()
fun main() {}

// CASE: missing_argument_of_a_typealias
// NAMES:
// FILE: Main.kt
open class A :
    T()
typealias T =
    B<Missing>
open class B<X> :
    A()
fun main() {}

// CASE: missing_nested_name
// NAMES:
// FILE: Main.kt
open class A :
    B.Missing()
open class B :
    A()
fun main() {}

// CASE: arguments_for_none
// NAMES:
// FILE: Main.kt
open class A :
    B<Int>()
open class B :
    A()
fun main() {}

// CASE: missing_delegate
// NAMES:
// FILE: Main.kt
interface I :
    I
class C(c: C) :
    C by missing
fun main() {}

// CASE: missing_names_in_a_nested_class
// NAMES:
// FILE: Main.kt
open class A :
    B.N()
open class B :
    A() {
    open class N :
        Missing<Gone>(),
        Lost
}
fun main() {}

// CASE: projection_after_the_cycle
// NAMES:
// FILE: Main.kt
interface L<T>
interface I :
    I,
    L<in Int>
fun main() {}

// CASE: missing_names_beside_the_supertype
// NAMES:
// FILE: Main.kt
interface I<T : Missing> :
    I<T> {
    fun f(): Missing
}
fun main() {}

// CASE: too_few
// NAMES:
// FILE: Main.kt
open class A :
    B()
open class B<T> :
    A()
fun main() {}

// CASE: too_many
// NAMES:
// FILE: Main.kt
open class A :
    B<Int, Int>()
open class B<T> :
    A()
fun main() {}

// CASE: right
// NAMES:
// FILE: Main.kt
open class A :
    B<Int>()
open class B<T> :
    A()
fun main() {}

// CASE: nested_in_a_generic_class
// NAMES:
// FILE: Main.kt
open class A :
    B.N()
open class B<T> :
    A() {
    open class N
}
fun main() {}

// CASE: inner
// NAMES:
// FILE: Main.kt
open class O<T> {
    open inner class A :
        B<Int>()
    open inner class B<X> :
        A()
}
fun main() {}

// CASE: local
// NAMES:
// FILE: Main.kt
fun f() {
    open class X {
        open inner class A :
            C<Int>()
        open inner class C :
            A()
    }
}
fun main() {}

// CASE: same_name_on_the_same_line
// NAMES:
// FILE: Main.kt
interface I : I, Missing; interface J : Missing
fun main() {}

// CASE: same_name_in_another_file
// NAMES:
// FILE: A.kt
interface J : Missing
fun f(m: Missing) {}
// FILE: Main.kt
interface I :
    I,
    Missing
val m: Missing? = null
fun main() {}

// CASE: same_name_in_a_bound_and_the_body
// NAMES:
// FILE: Main.kt
interface I<T : Missing> : I<Missing> { val m: Missing }
fun main() {}

// CASE: missing_before_and_after
// NAMES:
// FILE: Main.kt
interface I : Missing, I, Missing
fun main() {}

// CASE: projection_before_and_after
// NAMES:
// FILE: Main.kt
interface L<T>
interface M<T>
interface I :
    L<in Int>,
    I,
    M<in Int>
fun main() {}

// CASE: qualified_after_the_cycle
// NAMES:
// FILE: Main.kt
interface O
interface I :
    I,
    O.Missing,
    a.b.Missing
fun main() {}

// CASE: argument_of_an_argument
// NAMES:
// FILE: Main.kt
interface L<T>
interface I :
    I,
    L<L<Missing>>
fun main() {}

// CASE: function_type_after_the_cycle
// NAMES:
// FILE: Main.kt
interface I :
    I,
    (Missing) -> Gone
fun main() {}

// CASE: final_after_the_cycle
// NAMES:
// FILE: Main.kt
class F
interface J
open class A :
    A(),
    J
class B :
    F()
fun main() {}

// CASE: alias_with_arguments
// NAMES:
// FILE: Main.kt
open class A :
    T<Int>()
typealias T<X> = B<X>
open class B<X> :
    A()
fun main() {}

// CASE: alias_with_too_many_arguments
// NAMES:
// FILE: Main.kt
open class A :
    T<Int, Int>()
typealias T<X> = B<X>
open class B<X> :
    A()
fun main() {}

// CASE: alias_of_a_wrong_count
// NAMES:
// FILE: Main.kt
open class A :
    T()
typealias T = B<Int, Int>
open class B<X> :
    A()
fun main() {}

// CASE: inner_with_a_wrong_outer_count
// NAMES:
// FILE: Main.kt
open class O<T> {
    open inner class A :
        O<Int, Int>.B<Int>()
    open inner class B<X> :
        A()
}
fun main() {}

// CASE: inner_with_outer_arguments
// NAMES:
// FILE: Main.kt
open class O<T> {
    open inner class A :
        O<T>.B<Int>()
    open inner class B<X> :
        A()
}
fun main() {}

// CASE: local_generic
// NAMES:
// FILE: Main.kt
fun <T> f() {
    open class X<Y> {
        open inner class A :
            C<Int>()
        open inner class C<Z> :
            A()
    }
}
fun main() {}

// CASE: java_generic
// NAMES:
// FILE: J.java
public interface J<T> extends A {}
// FILE: Main.kt
interface A :
    J<Int>
fun main() {}

// CASE: java_generic_too_few
// NAMES:
// FILE: J.java
public interface J<T> extends A {}
// FILE: Main.kt
interface A :
    J
fun main() {}

// CASE: missing_in_a_later_file
// NAMES:
// FILE: A.kt
interface I : J, Missing
// FILE: Main.kt
interface J : I, Missing
fun main() {}

// CASE: missing_in_the_alias_of_an_earlier_file
// NAMES:
// FILE: A.kt
typealias T = B<Missing>
// FILE: Main.kt
open class A : T()
open class B<X> : A()
fun main() {}

// CASE: local_missing
// NAMES:
// FILE: Main.kt
fun f() {
    open class X {
        open inner class A : C<Missing>() { inner class Inner }
        open inner class C<T> : A()
    }
    val m: Missing? = null
}
fun main() {}

// CASE: alias_of_an_inner_class
// NAMES:
// FILE: Main.kt
open class O<T> {
    open inner class A :
        U()
    open inner class B<X> :
        A()
}
typealias U = O<Int>.B<Int>
fun main() {}

// CASE: annotated_and_projected_leads_back
// NAMES:
// FILE: Main.kt
interface I<T> :
    J<out T>
interface J<T> :
    I<*>
fun main() {}

// CASE: arity_without_a_cycle
// FILE: Main.kt
open class O<T> {
    open inner class N<X>
    inner class M : N<Int>()
    open class S<X>
    class U : S<T2>()
    class T2
}
typealias A1<X> = O.S<X>
typealias A2 = O.S<Int>
class C1 : A1<String>()
class C2 : A2()
class C3 : O.S<C3>()
fun <T> f(t: T): String {
    open class L<X>(val x: X, val t: T)
    class K : L<Int>(1, t)
    open class Out<Y> { open inner class I1<Z>(val z: Z); inner class I2 : I1<Int>(2) }
    return "${K().x} ${K().t} ${Out<String>().I2().z}"
}
fun main() { O<Int>().M(); O.U(); C1(); C2(); C3(); println(f("ok")) }

// CASE: inner_with_outer_arguments_without_a_cycle
// FILE: Main.kt
open class O<T> {
    open inner class N<X>
    open inner class M : O<T>.N<Int>()
    inner class P : O<T>.M()
}
fun f(): Int {
    open class X<Y> { open inner class A<Z>(val i: Int); inner class B : X<Y>.A<Int>(3) }
    return X<Int>().B().i
}
fun main() { O<Int>().P(); println(f()) }
