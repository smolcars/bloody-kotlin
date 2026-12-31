// The names in the header of a nested class are looked up in the superclasses of the classes around it, before the cycles
// among those are broken. That search has to end.

// CASE: annotation_in_the_class_that_closes_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B()
open class B : A() { @Deprecated("") class Nested }
fun main() {}

// CASE: annotation_in_the_class_that_opens_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B() { @Deprecated("") class Nested }
open class B : A()
fun main() {}

// CASE: annotation_in_a_class_that_extends_itself
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : A() { @Deprecated("") companion object }
fun main() {}

// CASE: supertype_and_bound_of_nested_classes
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B()
open class B : A() {
    class Nested : Runnable { override fun run() {} }
    class Bound<T : Runnable>
}
fun main() {}

// CASE: unknown_names_in_a_cycle
// REJECT: cycle in the inheritance hierarchy
// REJECT: unresolved
// FILE: Main.kt
open class A : B()
open class B : A() {
    @Missing class Nested
    class Sub : MissingClass()
    class Bound<T : MissingBound>
}
fun main() {}

// CASE: annotation_below_the_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B()
open class B : C()
open class C : A()
open class D : B() { @Deprecated("") class Nested }
fun main() {}

// CASE: cycle_of_three_files
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
open class A : B()
fun main() {}
// FILE: Y.kt
open class B : C()
// FILE: Z.kt
open class C : A() { @Deprecated("") class Nested }

// CASE: annotations_in_each_file_of_a_cycle
// REJECT: cycle in the inheritance hierarchy
// OTHER LINES: kotlinc also reports the cycle in an earlier file if the header of a nested class there names something, ours only in the last
// FILE: A.kt
open class A : B() { @Deprecated("") class Nested }
// FILE: B.kt
open class B : C() { @Deprecated("") class Nested }
// FILE: Main.kt
open class C : A() { @Deprecated("") class Nested }
fun main() {}

// CASE: annotation_in_a_cycle_through_java
// REJECT: cycle in the inheritance hierarchy
// FILE: J.java
public class J extends K {}
// FILE: Main.kt
open class K : J() { @Deprecated("") class Nested }
fun main() {}

// CASE: annotation_in_a_local_cycle
// REJECT: cycle in the inheritance hierarchy
// FILE: Main.kt
fun main() {
    class L {
        open inner class A : D.B()
        inner class D { open inner class B : A() { @Deprecated("") inner class Nested } }
    }
}

// CASE: inherited_and_shadowed_names
// FILE: Main.kt
annotation class Mark(val n: Int)
annotation class Far(val n: Int)
open class A {
    annotation class Mark(val s: String)
    annotation class Low(val s: String)
    open class Base { fun name() = "A.Base" }
}
open class Middle : A() { annotation class Low(val n: Int) }
open class B : Middle() {
    @Mark("m") @Low(1) @Far(2) class Nested : Base()
    class Bound<T : Base>
}
@Mark(7) class Top
fun main() {
    println(B.Nested::class.java.annotations.map { it.annotationClass.java.name })
    println(Top::class.java.annotations.map { it.annotationClass.java.name })
    println(B.Nested().name())
    println(B.Bound::class.java.typeParameters[0].bounds[0])
}
