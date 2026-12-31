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
