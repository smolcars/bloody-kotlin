// kotlinc resolves the supertypes of one file after the other, ordered by path, and reports a cycle in the files from the one where it
// knows all of it. For a nested class or typealias, it first resolves all supertypes of the class around it, in whatever file they are.

// CASE: nested_class
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { class N }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: companion
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { companion object }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: inner_class
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { inner class N }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: interface_in_an_interface
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B { interface N }
// FILE: Main.kt
interface B : A
fun main() {}

// CASE: nested_typealias
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { typealias T = Int }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: members_that_kotlinc_does_not_look_into
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { @Deprecated("") fun f() { class L }; val x = object {} }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: enum_entry_with_a_body
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B
enum class E : A { X { fun f() {} } }
// FILE: Main.kt
interface B : A
fun main() {}

// CASE: class_in_an_enum_entry
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B
enum class E : A { X { inner class K } }
// FILE: Main.kt
interface B : A
fun main() {}

// CASE: class_in_an_enum_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B
enum class E : A { X; class N }
// FILE: Main.kt
interface B : A
fun main() {}

// CASE: class_below_the_cycle_in_an_earlier_file
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class X : B() { class N }
// FILE: B.kt
open class B : C()
// FILE: Main.kt
open class C : B()
fun main() {}

// CASE: class_below_the_cycle_in_a_file_between
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
// FILE: B.kt
open class X : A() { class N }
// FILE: C.kt
open class B : C()
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: nested_class_that_extends_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
class P { class N : A() }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: nested_class_that_extends_the_cycle_around_another
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
class P { class N : A() { class M } }
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: supertype_nested_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class X : B.S()
// FILE: Main.kt
open class B : A() { open class S }
fun main() {}

// CASE: supertype_nested_in_the_cycle_around_another
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class X : B.S() { class N }
// FILE: Main.kt
open class B : A() { open class S }
fun main() {}

// CASE: nested_class_in_the_last_file
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
// FILE: B.kt
open class B : C()
// FILE: Main.kt
open class C : A() { class N }
fun main() {}

// CASE: nested_class_in_the_file_between
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
// FILE: B.kt
open class B : C() { class N }
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: other_order_of_declarations
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
class Y { class Z }
open class X : A() { class N }
open class A : B()
// FILE: Main.kt
fun main() {}
open class B : A()

// CASE: other_order_of_files
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class C : A() { @Deprecated("") class Nested }
fun main() {}
// FILE: B.kt
open class B : C() { @Deprecated("") class Nested }
// FILE: A.kt
open class A : B() { @Deprecated("") class Nested }

// CASE: files_in_folders
// REJECT: cycle in the inheritance hierarchy
// FILE: b/A.kt
open class A : B() { class N }
// FILE: a/Z.kt
open class B : C()
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: two_cycles
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B() { class N }
open class C : D()
// FILE: Main.kt
open class B : A()
open class D : C()
fun main() {}

// CASE: cycle_after_one_that_was_reported
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface I : J, K
interface J : I
// FILE: B.kt
interface X : I { class N }
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: cycle_before_one_that_was_reported
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface I : K, J
interface J : I
// FILE: B.kt
interface X : I { class N }
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: cycle_in_a_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B { class N }
// FILE: B.kt
interface B : A, C
// FILE: Main.kt
interface C : B
fun main() {}

// CASE: classes_nested_in_others
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
class O { open class A : P.B() }
// FILE: Main.kt
class P { open class B : O.A() }
fun main() {}

// CASE: classes_nested_in_others_around_another
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
class O { open class A : P.B() { class N } }
// FILE: Main.kt
class P { open class B : O.A() }
fun main() {}

// CASE: through_java
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public class J extends L {}
// FILE: A.kt
open class K : J() { class N }
// FILE: Main.kt
open class L : K()
fun main() {}

// CASE: through_java_without_a_nested_class
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public class J extends L {}
// FILE: A.kt
open class K : J()
// FILE: Main.kt
open class L : K()
fun main() {}

// CASE: type_parameters
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A<T> : B<T>() { class N }
// FILE: Main.kt
open class B<T> : A<T>()
fun main() {}

// CASE: class_nested_twice
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
// FILE: B.kt
class X { open class Y : A() { object Z } }
// FILE: C.kt
open class B : C()
// FILE: Main.kt
open class C : B()
fun main() {}

// CASE: nested_class_that_extends_a_later_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class X { open class Y : C() { class N } }
// FILE: B.kt
open class B : C()
// FILE: Main.kt
open class C : B()
fun main() {}

// CASE: nested_class_outside_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
class Ok : Runnable { override fun run() {}; class N; companion object { class M } }
// FILE: B.kt
open class B : C()
// FILE: Main.kt
open class C : B()
fun main() {}

// CASE: delegation_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface I : J { class N }
class D(i: I) : I by i
// FILE: Main.kt
interface J : I
fun main() {}

// CASE: supertype_by_a_typealias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
open class X : B.T()
// FILE: Main.kt
open class B : A() { typealias T = S }
fun main() {}

// CASE: typealias_that_names_one_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
typealias U = List<B.T>
// FILE: Main.kt
open class B : A() { typealias T = S }
fun main() {}

// CASE: function_type_that_names_a_typealias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
typealias U = (B.T) -> Unit
// FILE: Main.kt
open class B : A() { typealias T = S }
fun main() {}

// CASE: supertype_by_two_typealiases
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
open class X : U()
// FILE: Main.kt
typealias U = B.T
open class B : A() { typealias T = S }
fun main() {}

// CASE: type_argument_by_a_typealias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
interface G<T>
class X : G<B.T>
// FILE: Main.kt
open class B : A() { typealias T = S }
fun main() {}

// CASE: signature_that_names_a_typealias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
open class S
fun f(x: B.T) {}
// FILE: Main.kt
open class B : A() { typealias T = S }
fun main() {}

// CASE: typealias_of_a_class_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
typealias U = B
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: typealias_in_the_cycle_with_a_nested_class
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias in expansion: T
// FILE: A.kt
open class A : T() { class N }
// FILE: B.kt
typealias T = C
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: typealias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : T()
// FILE: B.kt
typealias T = C
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: typealias_in_a_cycle_of_one_file
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias in expansion: T
// FILE: Main.kt
open class A : T()
typealias T = C
open class C : A()
fun main() {}

// CASE: object_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface I : J
object O : I { interface N }
// FILE: Main.kt
interface J : I
fun main() {}

// CASE: through_java_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public class J extends A {}
// FILE: A.kt
open class X : J() { class N }
// FILE: B.kt
open class A : B()
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: typealias_nested_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: A.kt
open class A : B.T()
// FILE: Main.kt
open class S
open class B : A() {
    typealias T = S
}
fun main() {}

// CASE: typealias_known_before_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : C()
typealias T = A
// FILE: Main.kt
open class C : T()
fun main() {}

// CASE: chain_of_typealiases
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: A.kt
open class A : T()
typealias T = U
// FILE: Main.kt
typealias U = B
open class B : A()
fun main() {}

// CASE: self_cycle_before_another
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface I : I, K { class N }
// FILE: B.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: two_classes_before_another_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface J : I
// FILE: B.kt
interface I : J, K { class N }
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: supertype_nested_in_the_cycle_with_its_own
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B.N() { class X }
// FILE: Main.kt
open class B : A() {
    open class N : S()
}
open class S
fun main() {}

// CASE: self_cycle_through_an_earlier_typealias
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
typealias T = A
// FILE: B.kt
open class A : T()
fun main() {}

// CASE: typealias_in_an_argument_of_the_class_around
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
open class A : B()
class Outer<T> { inner class Inner }
typealias U = Outer<B.T>.Inner
// FILE: Main.kt
open class B : A() { typealias T = Int }
fun main() {}

// CASE: typealias_of_a_missing_name_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: unresolved
// FILE: A.kt
open class A : B()
typealias U = B.T
// FILE: Main.kt
open class B : A() { typealias T = Missing }
fun main() {}

// CASE: supertype_by_a_typealias_of_a_missing_name
// REJECT: cycle in the inheritance hierarchy
// REJECT: unresolved
// FILE: A.kt
open class A : B()
open class X : B.T()
// FILE: Main.kt
open class B : A() { typealias T = Missing }
fun main() {}

// CASE: java_class_nested_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public class J extends L {
    public static class Nested {}
}
// FILE: A.kt
open class K : J.Nested() { class N }
// FILE: Main.kt
open class L : K()
fun main() {}

// CASE: second_superclass_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: only one class
// FILE: A.kt
open class Other
open class X : Other(), A() { class N }
// FILE: B.kt
open class A : B()
// FILE: Main.kt
open class B : A()
fun main() {}

// CASE: chain_of_typealiases_in_two_files
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: A.kt
open class A : T1() { class N }
// FILE: B.kt
typealias T1 = T2
// FILE: C.kt
typealias T2 = C
// FILE: Main.kt
open class C : A()
fun main() {}

// CASE: nested_interface_that_is_being_resolved
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface O : P {
    interface I : K
}
interface P : O.I
// FILE: B.kt
interface X : O.I { interface N }
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: delegation_to_a_class_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: delegation is supported only for interfaces
// FILE: A.kt
open class A(b: B) : B by b
// FILE: Main.kt
open class B : A(B())
fun main() {}

// CASE: java_cycle_with_a_supertype_after
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public interface J extends A {}
// FILE: Main.kt
interface A :
    J,
    AutoCloseable
fun main() {}

// CASE: java_class_in_a_cycle_below_another
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public interface J extends I, K {}
// FILE: A.kt
interface I : J
// FILE: B.kt
interface X : J { interface N }
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: cycle_in_a_cycle_across_files
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B
// FILE: B.kt
interface B : A, C
// FILE: Main.kt
interface C : B
fun main() {}

// CASE: alias_loop_beside_a_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive
// FILE: A.kt
open class A : B()
typealias T = U
// FILE: Main.kt
open class B : A()
typealias U = T
fun main() {}

// CASE: companion_after_a_nested_interface
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface O : P {
    interface I : K
    companion object
}
interface P : O.I
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: companion_before_a_nested_interface
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface O : P {
    companion object
    interface I : K
}
interface P : O.I
// FILE: C.kt
interface K : L
// FILE: Main.kt
interface L : K
fun main() {}

// CASE: final_classes_in_two_files
// REJECT: cycle in the inheritance hierarchy
// REJECT: final
// FILE: A.kt
class A : B()
// FILE: Main.kt
class B : A()
fun main() {}

// CASE: final_classes_in_three_files
// REJECT: cycle in the inheritance hierarchy
// REJECT: final
// FILE: A.kt
class A : B()
// FILE: B.kt
class B : C() { class N }
// FILE: Main.kt
class C : A()
fun main() {}

// CASE: two_cycles_share_a_class
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B, C
// FILE: B.kt
interface B : A
// FILE: Main.kt
interface C : A
fun main() {}

// CASE: two_cycles_share_a_class_nested
// REJECT: cycle in the inheritance hierarchy
// FILE: A.kt
interface A : B, C { interface N }
// FILE: B.kt
interface B : A
// FILE: Main.kt
interface C : A
fun main() {}

// CASE: local_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
fun f() {
    open class X {
        open inner class A : C() { inner class Inner }
        open inner class C : A()
    }
}
fun main() {}
