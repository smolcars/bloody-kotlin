// For kotlinc, a class or typealias leads to the class around it, in whatever way its name is written. So a class can't have a supertype
// that is nested in itself or in what inherits from it.

// CASE: names_without_a_cycle
// FILE: sibling.kt
package sibling
open class A {
    open class N
    class M : N()
}
// FILE: child_of_the_class_around.kt
package child_of_the_class_around
open class A { class N : A() }
// FILE: sibling_through_another.kt
package sibling_through_another
class O {
    open class P : Q.R()
    open class Q { open class R }
}
// FILE: child_of_a_child.kt
package child_of_a_child
open class A : B()
open class B { open class N : A() }
// FILE: two_ways_to_the_class_around.kt
package two_ways_to_the_class_around
open class A : B.N()
open class B {
    open class N
    class X : A()
}
// FILE: delegates_to_its_companion.kt
package delegates_to_its_companion
interface I
class A : I by A { companion object : I }
// FILE: nested_alias_of_a_superclass.kt
package nested_alias_of_a_superclass
open class A
open class B : A() { typealias T = A }
class C : B.T()
// FILE: nested_alias.kt
package nested_alias
open class S
open class B { typealias T = S }
open class A : B.T()
// FILE: argument.kt
package argument
interface L<T>
class A : L<A.N> { class N }
// FILE: argument_by_an_alias.kt
package argument_by_an_alias
interface L<T>
typealias T = L<B.N>
class B : T { class N }
// FILE: imported_sibling.kt
package imported_sibling
import imported_sibling.O.N
open class O {
    open class N
    open class M : N()
}
class P : N()
// FILE: inner.kt
package inner
open class A {
    open inner class N
    inner class M : N()
}
// FILE: local.kt
package local
fun f() {
    open class A { open inner class N; inner class M : N() }
    A().M()
}
// FILE: Main.kt
fun main() { println("ok") }

// CASE: alias_with_an_argument_seen_first
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive
// FILE: Main.kt
interface L<X>
typealias T = L<U>
typealias U = A
open class A : U()
fun main() {}

// CASE: shared_from_the_middle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
interface X : B
interface A : B
interface B : C, D
interface C : A
interface D : A, E
interface E : D
fun main() {}

// CASE: typealias_nested_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: Main.kt
open class A : B.T()
open class S
open class B : A() {
    typealias T = S
}
fun main() {}

// CASE: chain_of_typealiases
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: Main.kt
open class A : T()
typealias T = U
typealias U = B
open class B : A()
fun main() {}

// CASE: supertype_nested_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B.N()
open class B : A() {
    open class N : S()
}
open class S
fun main() {}

// CASE: imported_nested
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
import O.N
open class O :
    N() {
    open class N
}
fun main() { println("ok") }

// CASE: imported_nested_with_another_name
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
import O.N as X
open class O :
    X() {
    open class N
}
fun main() { println("ok") }

// CASE: qualified_nested
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class O :
    O.N() {
    open class N
}
fun main() { println("ok") }

// CASE: alias_of_nested
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: Main.kt
open class O :
    T() {
    open class N
}
typealias T = O.N
fun main() { println("ok") }

// CASE: imported_alias_in_the_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: Main.kt
import B.T
open class A :
    T()
open class S
open class B :
    A() {
    typealias T =
        S
}
fun main() { println("ok") }

// CASE: alias_of_a_nested_alias
// REJECT: cycle in the inheritance hierarchy
// REJECT: recursive type alias
// FILE: Main.kt
open class A :
    U()
typealias U =
    B.T
open class S
open class B :
    A() {
    typealias T =
        S
}
fun main() { println("ok") }

// CASE: nested_with_two_supertypes
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
interface I
open class S
open class A :
    B.N()
open class B :
    A() {
    open class N :
        S(),
        I
}
fun main() { println("ok") }

// CASE: nested_without_a_supertype
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A :
    B.N()
open class B :
    A() {
    open class N
}
fun main() { println("ok") }

// CASE: nested_twice
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class S
open class A :
    B.N.M()
open class B :
    A() {
    open class N :
        S() {
        open class M :
            S()
    }
}
fun main() { println("ok") }

// CASE: beside_the_nested_class
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class S
open class A :
    B.N()
open class B :
    A() {
    open class N :
        S()
    class X :
        S()
    class Y :
        N()
    typealias Z =
        S
}
fun main() { println("ok") }

// CASE: interface_in_a_companion
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
class A :
    A.C.I {
    companion object C { interface I }
}
fun main() { println("ok") }

// CASE: missing_name_in_a_nested_class
// REJECT: cycle in the inheritance hierarchy
// REJECT: unresolved
// FILE: Main.kt
open class A :
    B.N()
open class B :
    A() {
    open class N :
        Missing()
}
fun main() { println("ok") }
