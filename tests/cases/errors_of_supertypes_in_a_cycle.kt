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

// CASE: missing_argument_of_a_delegate_in_an_interface
// NAMES:
// FILE: Main.kt
interface I<T> : I<
    Missing
> by d
val d: I<Int> = TODO()
fun main() {}

// CASE: missing_argument_of_a_delegate
// NAMES:
// FILE: Main.kt
class C<T>(d: C<T>) : C<
    Missing
> by d
fun main() {}

// CASE: annotation_above
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
open class A :
    @Mark
        B()
open class B :
    @Mark
        A()
fun main() {}

// CASE: second_class
// NAMES:
// FILE: Main.kt
open class S
open class A :
    S(),
    B()
open class B :
    A()
fun main() {}

// CASE: class_before_the_cycle
// NAMES:
// FILE: Main.kt
open class S
open class A :
    B(),
    S()
open class B :
    A()
fun main() {}

// CASE: class_of_an_interface
// NAMES:
// FILE: Main.kt
interface I :
    A
open class A :
    I
fun main() {}

// CASE: twice
// NAMES:
// FILE: Main.kt
interface A :
    B,
    B
interface B :
    A
fun main() {}

// CASE: other_twice
// NAMES:
// FILE: Main.kt
interface S
interface A :
    B,
    S,
    S
interface B :
    A
fun main() {}

// CASE: not_initialized
// NAMES:
// FILE: Main.kt
open class A :
    B
open class B :
    A()
fun main() {}

// CASE: nullable
// NAMES:
// FILE: Main.kt
open class A :
    B?()
open class B :
    A()
fun main() {}

// CASE: nullable_alias
// NAMES:
// FILE: Main.kt
open class A :
    BT()
typealias BT = B?
open class B :
    A()
fun main() {}

// CASE: overrides_what_it_lost
// NAMES:
// FILE: Main.kt
open class A :
    B() {
    fun f() {
        g()
        this.g()
    }
    override fun toString() = ""
    override fun g() {}
}
open class B :
    A() {
    open fun g() {}
}
fun main() {}

// CASE: abstract_member_it_lost
// NAMES:
// FILE: Main.kt
class A :
    B()
abstract class B :
    A() {
    abstract fun f()
}
fun main() {}

// CASE: interface_after_the_cycle
// NAMES:
// FILE: Main.kt
interface Unrelated { fun mustImplement(): Int }
open class A :
    A(),
    Unrelated
fun main() {}

// CASE: inner_without_a_receiver
// NAMES:
// FILE: Main.kt
open class A :
    BO<Int>.B()
open class BO<T> {
open inner class B :
    A()
}
fun main() {}

// CASE: inner_without_a_receiver_in_an_earlier_file
// NAMES:
// FILE: A.kt
open class A :
    BO<Int>.B()
// FILE: Main.kt
open class BO<T> {
open inner class B :
    A()
}
fun main() {}

// CASE: inner_without_a_receiver_in_a_local_class
// NAMES:
// FILE: Main.kt
fun f() {
open class X {
open inner class A :
    B<Int>.N()
open inner class B<T> :
    A() {
    open inner class N
}
}
}
fun main() {}

// CASE: receiver_lost_with_the_supertype
// NAMES:
// FILE: Main.kt
open class A :
    B() {
    open inner class X :
        B.N()
}
open class B :
    A() {
    open inner class N
}
fun main() {}

// CASE: constructor_argument_required
// NAMES:
// FILE: Main.kt
open class A :
    B()
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_supplied
// NAMES:
// FILE: Main.kt
open class A :
    B(1)
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_optional
// NAMES:
// FILE: Main.kt
open class A :
    B()
open class B(x: Int = 1) :
    A()
fun main() {}

// CASE: constructor_argument_required_in_an_earlier_file
// NAMES:
// FILE: A.kt
open class A :
    B()
// FILE: B.kt
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_required_beside_a_delegate
// NAMES:
// FILE: Main.kt
open class O<T> :
    B() {
    open inner class Inner
}
class B(x: O<Int>.Inner) :
    O<Int>.Inner by x
fun main() {}

// CASE: constructor_argument_supplied_beside_a_delegate
// NAMES:
// FILE: Main.kt
open class O<T>(y: O<Int>.Inner) :
    B(y) {
    open inner class Inner
}
class B(x: O<Int>.Inner) :
    O<Int>.Inner by x
fun main() {}

// CASE: constructor_argument_required_in_a_local_class
// NAMES:
// FILE: Main.kt
fun f() {
    open class X {
        open inner class A :
            B()
        open inner class B(x: Int) :
            A()
    }
}
fun main() {}

// CASE: constructor_argument_required_in_a_lambda
// NAMES:
// FILE: Main.kt
fun h() = run {
    val x = object {
        open inner class A :
            B()
        open inner class B(x: Int) :
            A()
    }
    x.toString()
}
fun main() {}

// CASE: constructor_argument_of_a_wrong_type
// NAMES:
// FILE: Main.kt
open class A :
    B("")
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_of_a_generic_class
// NAMES:
// FILE: Main.kt
open class A :
    B<String>(1)
open class B<T>(x: T) :
    A()
fun main() {}

// CASE: constructor_arguments_that_are_right
// NAMES:
// FILE: Main.kt
open class A<S>(s: S) :
    B<S>(s)
open class B<T>(x: T) :
    A<T>(x)
fun main() {}

// CASE: constructor_that_is_protected
// NAMES:
// FILE: Main.kt
open class A :
    B()
open class B protected constructor() :
    A()
fun main() {}

// CASE: constructor_called_without_a_primary_one
// NAMES:
// FILE: Main.kt
open class A :
    B {
    constructor() :
        super()
}
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_required_without_a_cycle
// NAMES:
// FILE: Main.kt
open class A :
    B()
open class B(x: Int)
fun main() {}

// CASE: alias_of_an_inner_class_in_the_cycle
// NAMES:
// FILE: Main.kt
open class A :
    BT()
typealias BT = BO<Int>.B
open class BO<T> {
open inner class B :
    A()
}
fun main() {}

// CASE: alias_of_an_inner_class_in_a_later_file
// NAMES:
// FILE: A.kt
open class A :
    BT()
// FILE: Main.kt
typealias BT = BO<Int>.B
open class BO<T> {
open inner class B :
    A()
}
fun main() {}

// CASE: alias_of_an_inner_class_without_a_cycle
// NAMES:
// FILE: Main.kt
open class S0
typealias BT = BO<Int>.B
open class BO<T> {
open inner class B :
    S0()
}
open class A :
    BT()
fun main() {}

// CASE: alias_of_an_inner_class_in_an_earlier_file
// NAMES:
// FILE: A.kt
typealias AT = AO<Int>.A
open class AO<T> {
open inner class A :
    B()
}
// FILE: Main.kt
open class B :
    AT()
fun main() {}

// CASE: inner_second_class
// NAMES:
// FILE: Main.kt
open class Other
open class O<T> : B() {
    open inner class Inner
}
open class B : Other(), O<Int>.Inner()
fun main() {}

// CASE: constructor_argument_required_of_a_second_class
// NAMES:
// FILE: Main.kt
open class S(x: Int)
open class A :
    S(),
    B()
open class B(x: Int) :
    A()
fun main() {}

// CASE: constructor_argument_beside_a_missing_type_argument
// NAMES:
// FILE: Main.kt
open class A :
    B<Missing>(1)
open class B<T>(x: T) :
    A()
fun main() {}

// CASE: constructor_that_is_protected_with_an_argument
// NAMES:
// FILE: Main.kt
open class A :
    B(1)
open class B protected constructor(x: Int) :
    A()
fun main() {}

// CASE: constructor_that_is_protected_seen_from_inside
// NAMES:
// FILE: Main.kt
open class B protected constructor() :
    B.A() {
    open class A :
        B()
}
fun main() {}

// CASE: constructor_that_is_protected_seen_from_a_subclass
// NAMES:
// FILE: Main.kt
open class A :
    C.N()
open class B protected constructor()
open class C : B() {
    open class N :
        A()
    val b = object : B() {}
}
open class D : B {
    constructor() : super()
}
fun main() {}

// CASE: constructor_that_is_protected_without_a_cycle
// FILE: Main.kt
open class B protected constructor(val x: Int) { protected constructor() : this(2) }
open class A : B(1)
open class D : B { constructor() : super() }
fun main() {
    val o = object : B(3) {}
    class L : B()
    println("${A().x} ${D().x} ${o.x} ${L().x}")
}

// CASE: inner_superclass_named_by_a_lost_supertype
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested
    open class Plain
}
open class NestK : NestJ() {
    class Q : Nested()
    inner class R : Nested()
}
fun main() {}

// CASE: inner_superclass_by_its_full_name
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested
    open class Plain
}
open class NestK : NestJ() {
    inner class R : NestJ.Nested()
    class S : NestJ.Nested()
}
class T : NestJ.Nested()
fun main() {}

// CASE: inner_superclass_in_the_class_that_has_it
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested
    open class Plain
}
open class NestK : NestJ()
open class NestL : NestJ() {
    class U : Nested()
    inner class V : Nested()
}
fun main() {}

// CASE: arguments_of_a_class_named_by_a_lost_supertype
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested(x: Int)
    open class Plain(x: Int)
}
open class NestK : NestJ() {
    class P : Nested("")
    class O : Plain()
    class N : Plain(nothing)
    class M : Plain("")
}
fun main() {}

// CASE: arguments_of_a_class_by_its_full_name
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested(x: Int)
    open class Plain(x: Int)
}
open class NestK : NestJ() {
    class O : NestJ.Plain()
    class M : NestJ.Plain("")
    class L : NestJ.Plain(1)
}
fun main() {}

// CASE: arguments_of_a_nested_class_beside_a_lost_supertype
// NAMES:
// FILE: Main.kt
open class NestJ : NestK() {
    open inner class Nested
    open class Plain(x: Int)
}
open class NestK : NestJ() {
    open class Own(x: Int)
    class O : Own()
    class M : Own("")
    class L : Own(1)
}
fun main() {}

// CASE: inner_superclass_of_java_named_by_a_lost_supertype
// NAMES:
// FILE: Nest.java
public class Nest extends NestK {
    public class Nested {}
    public static class Plain { public Plain(int x) {} }
}
// FILE: Main.kt
open class NestK : Nest() {
    class Q : Nested()
    inner class R : Nested()
    class O : Plain()
}
fun main() {}

// CASE: arguments_of_an_inherited_class_without_a_cycle
// NAMES:
// FILE: Main.kt
open class NestJ {
    open inner class Nested(x: Int)
    open class Plain(x: Int)
}
open class NestK : NestJ() {
    class P : Nested(1)
    inner class R : Nested("")
    class O : Plain()
    class M : Plain("")
}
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

// CASE: missing_argument_of_a_delegate_without_a_primary_constructor
// NAMES:
// FILE: Main.kt
interface I<T> : C<T>
class C<T> : I<
    Missing
> by TODO() {
    constructor()
}
fun main() {}

// CASE: missing_argument_of_a_delegate_without_a_primary_constructor_in_a_later_file
// NAMES:
// FILE: A.kt
interface I<T> :
    C<T>
// FILE: Main.kt
class C<T> :
    I<Missing> by d {
    constructor()
}
val d: I<Int> = TODO()
fun main() {}

// CASE: missing_argument_beside_a_delegate_without_a_primary_constructor
// NAMES:
// FILE: Main.kt
interface J
interface I<T> : C<T>
class C<T> : J by TODO(), I<
    Missing
> {
    constructor()
}
fun main() {}

// CASE: missing_arguments_beside_and_in_a_delegate_without_a_primary_constructor
// NAMES:
// FILE: Main.kt
interface I<T> :
    C<T>
interface K<T> :
    C<T>
class C<T> :
    I<Missing>,
    K<Missing2> by d {
    constructor()
}
val d: K<Int> = TODO()
fun main() {}

// CASE: call_beside_a_lost_superclass
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
open class A : Parent("a"),
    A {
    constructor(i: Int) : super("b")
}
fun main() {}

// CASE: call_with_a_wrong_argument_beside_a_lost_superclass
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
open class A : Parent(1),
    A {
    constructor(i: Int) : super("b")
}
fun main() {}

// CASE: call_beside_a_lost_superclass_with_another_constructor
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
open class A :
    Parent("a"),
    B {
    constructor(i: Int) : super("b")
}
open class B :
    A(1)
fun main() {}

// CASE: call_with_a_wrong_argument_beside_a_lost_superclass_with_another_constructor
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
open class A :
    Parent(1),
    B {
    constructor(i: Int) : super("b")
}
open class B :
    A(1)
fun main() {}

// CASE: call_with_a_wrong_argument_beside_a_lost_superclass_in_a_local_class
// NAMES:
// FILE: Main.kt
fun f() {
    open class Parent(val s: String)
    open class A :
        Parent(1),
        A {
        constructor(i: Int) : super("b")
    }
}
fun main() {}

// CASE: call_with_a_wrong_argument_beside_a_lost_superclass_in_a_lambda
// NAMES:
// FILE: Main.kt
fun <T> twice(x: () -> T) = x()
fun <T> twice(x: () -> T, y: Int) = x()
fun f() = twice {
    open class Parent(val s: String)
    open class A :
        Parent(1),
        A {
        constructor(i: Int) : super("b")
    }
    1
}
fun main() {}

// CASE: call_with_a_wrong_argument_in_a_lambda_without_a_cycle
// NAMES:
// FILE: Main.kt
fun <T> twice(x: () -> T) = x()
fun <T> twice(x: () -> T, y: Int) = x()
fun f() = twice {
    open class Parent(val s: String)
    open class A :
        Parent(1) {
        constructor(i: Int) : super("b")
    }
    A(1)
}
fun main() {}

// CASE: call_of_a_generic_class_beside_a_lost_superclass
// NAMES:
// FILE: Main.kt
open class G<T>(t: T)
open class A :
    G<Int>("a"),
    A {
    constructor(i: Int) : super(1)
}
fun main() {}

// CASE: call_by_an_alias_beside_a_lost_superclass
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
typealias X = Parent
open class A :
    X(1),
    A {
    constructor(i: Int) : super("b")
}
fun main() {}

// CASE: call_with_a_wrong_argument_beside_a_lost_interface
// NAMES:
// FILE: Main.kt
open class Parent(val s: String)
interface I :
    A
open class A :
    Parent(1),
    I {
    constructor(i: Int) : super("b")
}
fun main() {}

// CASE: alias_of_itself_with_an_annotation_above
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
typealias T =
    @Mark
    T
fun main() {}

// CASE: alias_with_an_annotation_in_both_kinds_of_cycles
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
open class A : B() {
    typealias T = @Mark
        U
    typealias U = T
}
open class B : A.T()
fun main() {}

// CASE: annotated_uses_of_an_alias_that_leads_to_itself
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
typealias T = @Mark U
typealias U = T
typealias S = @Mark T
val x: @Mark S = TODO()
fun main() {}

// CASE: annotated_use_beside_an_alias_of_itself
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
typealias R = @Mark R
typealias U = @Mark Int
val x: @Mark U = TODO()
fun main() {}

// CASE: alias_of_a_function_with_an_annotation_above
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
typealias T =
    @Mark
    suspend () -> T
fun main() {}

// CASE: alias_in_a_cycle_with_an_annotation_above
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
open class A :
    B() {
    typealias T =
        @Mark
        A
}
open class B :
    A.T()
fun main() {}

// CASE: parentheses
// NAMES:
// FILE: Main.kt
interface I :
    (
    (
    I
    )
    )
fun main() {}

// CASE: parentheses_around_an_annotation
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
interface I :
    (
    @Mark
    I
    )
fun main() {}

// CASE: parentheses_around_a_class
// NAMES:
// FILE: Main.kt
open class A : (
    B
)
open class B : A()
fun main() {}

// CASE: parentheses_around_a_nullable_type
// NAMES:
// FILE: Main.kt
interface I : (
    I
)?
fun main() {}

// CASE: parentheses_in_a_local_class
// NAMES:
// FILE: Main.kt
fun f() {
    open class A :
        (
        A
        )
}
fun main() {}

// CASE: parentheses_in_an_earlier_file
// NAMES:
// FILE: A.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
interface I :
    (
    J
    )
// FILE: Main.kt
interface J :
    @Mark
    I
fun main() {}

// CASE: annotations_in_brackets
// NAMES:
// FILE: Main.kt
@Target(AnnotationTarget.TYPE) annotation class Mark
@Target(AnnotationTarget.TYPE) annotation class Other
interface I :
    @[Other
    Mark]
    I
fun main() {}

// CASE: alias_in_parentheses
// NAMES:
// FILE: Main.kt
typealias T =
    (
    T
    )
fun main() {}

// CASE: alias_in_parentheses_in_a_cycle
// NAMES:
// FILE: Main.kt
open class A :
    B() {
    typealias T =
        (
        A
        )
}
open class B :
    A.T()
fun main() {}

// CASE: aliases_in_parentheses_in_both_kinds_of_cycles
// NAMES:
// FILE: Main.kt
typealias T = (
    U
)
typealias U = (T)
open class A : B() { typealias V = (
    B) }
open class B : A.V()
fun main() {}

// CASE: nullable_alias_in_parentheses
// NAMES:
// FILE: Main.kt
typealias T =
    (
    T
    )?
fun main() {}

// CASE: enum
// NAMES:
// FILE: Main.kt
@Suppress("x")
internal
enum class E :
    B { X }
interface B :
    E
fun main() {}

// CASE: enum_with_a_comment
// NAMES:
// FILE: Main.kt
/** doc */
enum class E : B { X }
interface B : E
fun main() {}

// CASE: enum_with_an_annotation
// NAMES:
// FILE: Main.kt
annotation class Name(val s: String)
@Name(
    "x"
)
enum class E :
    B { X }
interface B :
    E
fun main() {}

// CASE: enum_that_names_itself
// NAMES:
// FILE: Main.kt
enum class E :
    E { X }
fun main() {}

// CASE: enum_that_names_its_nested_interface
// NAMES:
// FILE: Main.kt
class C {
    @Suppress("x")
    private
    enum class E :
        E.N { X; interface N }
}
fun main() {}

// CASE: enum_that_names_itself_by_an_alias
// NAMES:
// FILE: Main.kt
typealias X = E
enum class E :
    X { Y }
fun main() {}

// CASE: enum_in_two_cycles
// NAMES:
// FILE: Main.kt
interface A :
    E
interface B :
    E
enum class E :
    A,
    B { X }
fun main() {}

// CASE: two_enums_in_cycles
// NAMES:
// FILE: Main.kt
interface A :
    E,
    F
enum class E :
    A { X }
enum class F :
    A { X }
fun main() {}

// CASE: enum_in_a_later_file
// NAMES:
// FILE: A.kt
interface B :
    E
// FILE: Main.kt
enum class E :
    B { X }
fun main() {}

// CASE: enum_in_an_earlier_file
// NAMES:
// FILE: A.kt
enum class E :
    B { X }
// FILE: Main.kt
interface B :
    E
fun main() {}

// CASE: enum_nested_in_a_class_of_a_cycle
// NAMES:
// FILE: Main.kt
interface A : B {
    enum class E { X }
}
interface B : A
fun main() {}

// CASE: enum_that_names_a_cycle
// NAMES:
// FILE: Main.kt
interface A :
    A
enum class E :
    A { X }
enum class F { Y }
enum class G : I { Z }
interface I
fun main() {}

// CASE: enum_that_calls_a_class
// NAMES:
// FILE: Main.kt
open class O :
    E()
enum class E :
    O()
fun main() {}

// CASE: enum_that_calls_an_inner_class
// NAMES:
// FILE: Main.kt
open class O<T> :
    E() {
    open inner class Inner
}
enum class E :
    O<Int>.Inner()
fun main() {}

// CASE: enum_that_names_a_class_without_a_call
// NAMES:
// FILE: Main.kt
open class O :
    E
enum class E :
    O { X }
fun main() {}
