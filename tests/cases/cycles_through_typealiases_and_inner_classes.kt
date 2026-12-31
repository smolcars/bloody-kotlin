// What a supertype leads to for kotlinc isn't always the class it stands for. A typealias for its own parameter leads nowhere, and an
// annotation in a typealias leads to its class. The way from class to superclass has to end in both.

// CASE: identity_alias
// NAMES:
// FILE: Main.kt
typealias Id<T> = T
open class A : Id<A>()
fun main() {}

// CASE: identity_alias_in_two_files
// NAMES:
// FILE: A.kt
typealias Id<T> = T
open class A : Id<B>()
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: identity_alias_of_a_type_that_is_not_null
// NAMES:
// FILE: Main.kt
typealias NotNull<X> = X & Any
open class A : NotNull<A>() { fun f() = 1 }
fun main() {}

// CASE: identity_alias_in_a_local_class
// REJECT: typealias should expand to a class
// FILE: Main.kt
typealias Id<X> = X
val x = object {
open inner class A :
    Id<B>()
open inner class B :
    A()
}
fun main() {}

// CASE: identity_alias_beside_another_cycle
// NAMES:
// FILE: Main.kt
typealias Id<X> = X
open class S0
open class B :
    S0()
open class U :
    Id<A>()
open class D1 :
    D2()
open class D2 :
    D1()
fun main() {}

// CASE: identity_alias_and_a_cycle_in_later_files
// NAMES:
// FILE: A.kt
typealias Id<X> = X
open class A :
    Id<A>()
// FILE: B.kt
open class D1 :
    D2()
// FILE: Main.kt
open class D2 :
    D1()
fun main() {}

// CASE: identity_alias_and_a_cycle_in_earlier_files
// NAMES:
// FILE: A.kt
typealias Id<X> = X
open class D1 :
    D2()
// FILE: B.kt
open class D2 :
    D1()
// FILE: Main.kt
open class A :
    Id<A>()
fun main() {}

// CASE: annotation_on_an_alias
// NAMES:
// FILE: Main.kt
open class S
typealias T = @A.N S
open class A : T() {
    @Target(AnnotationTarget.TYPE) annotation class N
}
fun main() {}

// CASE: annotation_on_an_alias_of_an_earlier_file
// NAMES:
// FILE: A.kt
open class S
typealias T = @A.N S
// FILE: Main.kt
open class A : T() {
    @Target(AnnotationTarget.TYPE) annotation class N
}
fun main() {}

// CASE: annotation_on_an_alias_leads_no_further
// NAMES:
// FILE: A.kt
open class S0
typealias AT = @A.N S0
open class A :
    BT() {
    @Target(AnnotationTarget.TYPE) annotation class N
}
// FILE: Main.kt
typealias BT = @B.N S0
open class B :
    AT() {
    @Target(AnnotationTarget.TYPE) annotation class N
}
fun main() {}

// CASE: annotation_on_an_alias_before_a_nested_class
// NAMES:
// FILE: A.kt
open class S0
typealias AT = @A.N S0
open class B :
    AT() {
    open class N
}
// FILE: Main.kt
open class A :
    B.N() {
    @Target(AnnotationTarget.TYPE) annotation class N
}
fun main() {}

// CASE: outer_class_without_arguments
// NAMES:
// FILE: A.kt
open class A : O.B()
// FILE: Main.kt
open class O<T> {
    open inner class B : A()
}
fun main() {}

// CASE: inner_class_with_a_missing_argument
// NAMES:
// FILE: Main.kt
open class O<T> : B() {
    open inner class Inner<X>
}
open class B : O<Int>.Inner<Missing>()
fun main() {}

// CASE: nullable_inner_class
// NAMES:
// FILE: Main.kt
open class O<T> : B() {
    open inner class Inner
}
open class B : O<Int>.Inner?()
fun main() {}

// CASE: inner_alias
// NAMES:
// FILE: Main.kt
open class O<T> : O<Int>.TA() {
    inner typealias TA = Any
}
fun main() {}

// CASE: alias_in_a_local_class
// NAMES:
// FILE: Main.kt
fun f() {
    open class O {
        typealias T = A
        open inner class A : T()
    }
}
fun main() {}

// CASE: alias_of_an_alias_of_itself
// NAMES:
// FILE: Main.kt
open class A : B() {
    typealias T = U
    typealias U = T
}
open class B : A.T()
fun main() {}

// CASE: nested_class_named_in_a_nested_class
// NAMES:
// FILE: A.kt
open class S0
open class C :
    T0() {
    open class N : A.N()
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: B.kt
open class B<T> :
    A() {
    open class N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: C.kt
open class A :
    C.N() {
    open class N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: D.kt
typealias T0 = @A.M S0
// FILE: Main.kt
fun main() {}

// CASE: outer_class_by_an_annotation
// NAMES:
// FILE: A.kt
open class S0
typealias T0 = @CO.C.M S0
// FILE: B.kt
open class CO : T0() {
open class C :
    B.N() {
    open class N : CO.C()
    @Target(AnnotationTarget.TYPE) annotation class M
}
}
open class A :
    A() {
    open class N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: C.kt
open class B :
    CO.C() {
    open class N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: Main.kt
fun main() {}

// CASE: five_classes_in_four_files
// NAMES:
// FILE: A.kt
interface S0
typealias T0 = @A.M S0
interface EO {
interface E :
    B<Int>,
    C {
    interface N
    @Target(AnnotationTarget.TYPE) annotation class M
}
}
interface A :
    T0,
    B<Int> {
    interface N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: B.kt
interface C :
    EO.E {
    interface N : D
    @Target(AnnotationTarget.TYPE) annotation class M
}
typealias T2 = @B.M S0
// FILE: C.kt
typealias T3 = D
// FILE: D.kt
interface D :
    T2,
    T3 {
    interface N
    @Target(AnnotationTarget.TYPE) annotation class M
}
typealias T1 = @D.M S0
interface B<T> :
    T1,
    EO.E {
    interface N
    @Target(AnnotationTarget.TYPE) annotation class M
}
// FILE: Main.kt
fun main() {}

// CASE: unknown_name_beside_another_cycle
// NAMES:
// FILE: Main.kt
open class S0
open class B<T> :
    S0()
open class U :
    A()
open class D1 :
    D2()
open class D2 :
    D1()
fun main() {}

// CASE: wrong_count_and_a_cycle_in_later_files
// NAMES:
// FILE: A.kt
open class A<T> :
    A()
// FILE: B.kt
open class D1 :
    D2()
// FILE: Main.kt
open class D2 :
    D1()
fun main() {}

// CASE: wrong_count_and_a_cycle_in_earlier_files
// NAMES:
// FILE: A.kt
open class D1 :
    D2()
// FILE: B.kt
open class D2 :
    D1()
// FILE: Main.kt
open class A<T> :
    A()
fun main() {}

// CASE: diamond_without_a_cycle
// FILE: Main.kt
interface Top { fun name() = "top" }
interface Left : Top { interface Nested : Top }
interface Right : Left.Nested, Top
typealias Both = Right
typealias Boxed<T> = Box<T>
open class Box<T>(val value: T) : Left {
    open inner class In : Both { fun get() = value }
}
class Bottom : Boxed<Int>(1), Both, Left {
    inner class Own : In()
}
fun main() { println("${Bottom().Own().get()} ${Bottom().Own().name()} ${Bottom().name()}") }

// CASE: missing_name_and_outer_class_without_arguments
// REJECT: unresolved
// FILE: Main.kt
open class O<T> :
    A() {
    open inner class B<V>
}
open class A :
    O.B<Missing>()
fun main() {}

// CASE: missing_name_and_outer_class_with_too_many_arguments
// REJECT: unresolved
// FILE: Main.kt
open class O<T> :
    A() {
    open inner class B<V>
}
open class A :
    O<Int, Int>.B<Missing>()
fun main() {}

// CASE: missing_name_and_outer_class_of_java_without_arguments
// REJECT: unresolved
// FILE: J.java
public class J<T> extends A { public class Inner<U> {} }
// FILE: Main.kt
open class A : J.Inner<Missing>()
fun main() {}

// CASE: missing_name_and_outer_class_with_arguments
// NAMES:
// FILE: Main.kt
open class O<T> : A() {
    open inner class B<V>
    open inner class C
    class S<W>
    inner typealias T0 = Any
    typealias T1 = Any
}
open class A :
    O<Int>.B<Missing>()
fun main() {}

// CASE: missing_name_in_the_arguments_of_the_outer_class
// NAMES:
// FILE: Main.kt
open class O<T> : A() {
    open inner class B<V>
    open inner class C
    class S<W>
    inner typealias T0 = Any
    typealias T1 = Any
}
open class A :
    O<Missing>.B<Missing2>()
fun main() {}

// CASE: missing_name_and_outer_class_with_arguments_beside_another_cycle
// NAMES:
// FILE: Main.kt
open class A :
    O<Int>.B<Missing>,
    Z {
    constructor()
}
interface Z :
    A
open class O<T> :
    A() {
    open inner class B<V>
    inner typealias T0 = Any
    inner typealias T1<V> = B<V>
}
fun main() {}

// CASE: missing_name_and_outer_class_of_java_with_arguments
// NAMES:
// FILE: J.java
public class J<T> extends A { public class Inner<U> {} }
// FILE: Main.kt
open class A :
    J<Int>.Inner<Missing>,
    Z {
    constructor()
}
interface Z :
    A
fun main() {}

// CASE: inner_alias_without_outer_arguments
// NAMES:
// FILE: Main.kt
open class O<T> : A() {
    open inner class B<V>
    open inner class C
    class S<W>
    inner typealias T0 = Any
    typealias T1 = Any
}
open class A :
    O.T0()
fun main() {}

// CASE: inner_alias_without_outer_arguments_in_its_class
// NAMES:
// FILE: Main.kt
open class O<T> : O.B() {
    inner typealias B = Any
}
fun main() {}

// CASE: inner_alias_without_outer_arguments_beside_another_cycle
// NAMES:
// FILE: Main.kt
open class A :
    O.T0,
    Z {
    constructor()
}
interface Z :
    A
open class O<T> :
    A() {
    open inner class B<V>
    inner typealias T0 = Any
    inner typealias T1<V> = B<V>
}
fun main() {}

// CASE: alias_of_an_inner_alias_without_outer_arguments
// NAMES:
// FILE: Main.kt
typealias X =
    O.T0
open class A :
    X {
    constructor()
}
open class O<T> :
    A() {
    open inner class B<V>
    inner typealias T0 = Any
    inner typealias T1<V> = B<V>
}
fun main() {}

// CASE: inner_alias_with_outer_arguments
// NAMES:
// FILE: Main.kt
open class O<T> : A() {
    open inner class B<V>
    open inner class C
    class S<W>
    inner typealias T0 = Any
    typealias T1 = Any
}
open class A :
    O<Int>.T0()
fun main() {}

// CASE: missing_name_and_a_class_between_without_arguments
// REJECT: unresolved
// FILE: Main.kt
open class P<T> :
    A() {
    open inner class O<U> { open inner class B<V> }
}
open class A :
    P<Int>.O.B<Missing>()
fun main() {}

// CASE: missing_name_and_a_class_between_without_parameters
// NAMES:
// FILE: Main.kt
open class P<T> :
    A() {
    open inner class O { open inner class B<V> }
}
open class A :
    P<Int>.O.B<Missing>()
fun main() {}

// CASE: missing_name_in_a_nested_class_of_the_outer_class
// NAMES:
// FILE: Main.kt
open class O<T> :
    C() {
    open inner class B<V>
    open class N :
        B<Missing>()
}
open class C :
    O.N()
fun main() {}

// CASE: missing_name_in_a_nested_class_beside_another_cycle
// NAMES:
// FILE: Main.kt
open class Q<T> :
    Q.N(),
    Z {
    open inner class B<V>
    open class N :
        B<Missing>()
}
interface Z :
    Q<Int>
fun main() {}

// CASE: missing_name_in_a_nested_class_that_the_inner_class_extends
// NAMES:
// FILE: Main.kt
open class O<T> {
    open inner class B<V> :
        N()
    open class N :
        B<Missing>()
}
fun main() {}

// CASE: nested_class_that_the_inner_class_extends
// REJECT: cycle
// FILE: Main.kt
open class O<T> {
    open inner class B<V> :
        N()
    open class N :
        B<Int>()
}
fun main() {}

// CASE: missing_name_in_an_alias_of_another_class
// REJECT: unresolved
// FILE: Main.kt
package p
import p.O.B
open class O<T> : X.Y() {
    open inner class B<V>
}
class X { typealias Y = B<Missing> }
fun main() {}

// CASE: missing_name_in_an_alias_of_another_class_from_java
// REJECT: unresolved
// FILE: J.java
package p;
public class J<T> extends A { public class B<V> {} }
// FILE: Main.kt
package p
import p.J.B
open class A : X.Y()
class X { typealias Y = B<Missing> }
fun main() {}

// CASE: missing_name_in_an_alias_of_a_subclass
// NAMES:
// FILE: Main.kt
package p
import p.O.B
open class O<T> : X.Y() {
    open inner class B<V>
}
class X : O<Int>() { typealias Y = B<Missing> }
fun main() {}

// CASE: missing_name_in_an_alias_of_the_outer_class
// NAMES:
// FILE: Main.kt
package p
import p.O.B
open class O<T> : O.Y() {
    open inner class B<V>
    typealias Y = B<Missing>
}
fun main() {}

// CASE: inner_alias_and_a_class_around_without_arguments
// REJECT: 'inner' is not applicable
// FILE: Main.kt
open class O<T> : O.M.B() { inner class M { inner typealias B = Any } }
fun main() {}

// CASE: inner_alias_and_a_class_between_without_arguments
// REJECT: 'inner' is not applicable
// FILE: Main.kt
open class O<T> : O<Int>.M.B() { inner class M<U> { inner typealias B = Any } }
fun main() {}

// CASE: imported_inner_alias_without_outer_arguments
// REJECT: 'inner' is not applicable
// FILE: Main.kt
package p
import p.O.B
open class O<T> : B() { inner typealias B = Any }
fun main() {}

// CASE: inner_alias_and_a_class_around_with_arguments
// NAMES:
// FILE: Main.kt
open class O<T> : O<Int>.M.B() { inner class M { inner typealias B = Any } }
fun main() {}

// CASE: inner_alias_and_classes_with_arguments
// NAMES:
// FILE: Main.kt
open class O<T> : O<Int>.M<Int>.B() { inner class M<U> { inner typealias B = Any } }
fun main() {}

// CASE: inner_alias_in_an_inner_class_without_outer_arguments
// NAMES:
// FILE: Main.kt
open class O<T> :
    A() {
    inner typealias B = Any
    open inner class N :
        O.B()
}
open class A :
    O<Int>.N()
fun main() {}

// CASE: inner_alias_in_a_subclass
// NAMES:
// FILE: Main.kt
open class O<T> :
    A() {
    inner typealias B = Any
}
open class S : O<Int>() {
    open inner class N :
        B()
}
open class A :
    S.N()
fun main() {}

// CASE: inner_alias_in_a_nested_class
// NAMES:
// FILE: Main.kt
open class O<T> :
    A() {
    inner typealias B = Any
    open class N :
        B()
}
open class A :
    O.N()
fun main() {}

// CASE: missing_name_in_the_outer_arguments_of_an_inner_alias
// NAMES:
// FILE: Main.kt
open class O<T> : O<Missing>.B() { inner typealias B = Any }
fun main() {}
