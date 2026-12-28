// The return type of a setter that isn't `Unit`, or that the program can't use.
// CASE: 1 beside other mistakes
// NAMES:
class D {
    operator fun getValue(a: Any?, b: Any?) = 1
    operator fun setValue(a: Any?, b: Any?, c: Int) {}
}
var y: Int by D()
    set(v): Int {}
var s3 = 1
    set(v): Unit? { field = v }
var s4 = 1
    set(v): Missing { field = v }
class C { class Unit; var s5 = 1
    set(v): Unit { field = v } }
interface I { var s6: Int
    get() = 1
    set(v): Int {} }
var Int.s7: Int
    get() = 1
    set(v): String {}
// CASE: 2 with other classes named Unit
// NAMES:
class C2 { class Unit
    var x get() = 1
        set(v): Unit { println(v) } }
class D<Unit> {
    var x get() = 1
        set(v): Unit { println(v) } }
var <Unit> Unit.y
    get() = 0
    set(v): Unit {}
var Int.z: Int
    set(v): Int {}
fun f() {
    class Unit
    class Box {
        var x = 1
            set(v): Unit { field = v }
    }
}
var e = 0
    set(v): Int = v
// CASE: 3 that is deprecated or needs an opt-in
// NAMES:
@Deprecated("x", level = DeprecationLevel.ERROR) typealias Old = Unit
@Deprecated("x", level = DeprecationLevel.ERROR) typealias OldI = Int
@RequiresOptIn @Target(AnnotationTarget.TYPEALIAS) annotation class Exp
@Exp typealias U = Unit
var b = 1
    set(v): Old { field = v }
var a = 1
    set(v): U { field = v }
var d: Int
    get(): OldI = 1
    set(v: OldI) {}
val f get(): OldI = 1
// CASE: 4 of a class kotlin
// NAMES:
package shadow
class kotlin { class Unit }
var x = 0
    set(v): kotlin.Unit { field = v }
// CASE: 5 by a typealias to a class of a class kotlin
// NAMES:
package shadow
class kotlin { class Unit; class Int }
typealias Done = kotlin.Unit
var x = 0
    set(v): Done { field = v }
val i: kotlin.Int = 1
// CASE: 6 that is no Unit
// NAMES:
@Target(AnnotationTarget.TYPE)
annotation class A
var a = 0
    set(v): @A String { field = v }
var b = 0
    set(v): (Unit?) { field = v }
var c = 0
    set(v): String = v
var d = 0
    set(v): String { if (v > 1) return 5; field = v }
// CASE: 7 in parentheses
// NAMES:
class D {
    operator fun getValue(a: Any?, b: Any?) = 1
    operator fun setValue(a: Any?, b: Any?, c: Int) {}
}
annotation class A
var y: Int by D()
    set(v): (String) {}
// CASE: 8 named like a type parameter
// NAMES:
class C<Unit> {
    var Int.z: Int
        set(v): Unit {}
}
class D<T> {
    var Int.z: Int
        set(v): T {}
}
// CASE: 9 with a type argument
// NAMES:
// ONLY JETBRAINS: Main.kt:7:17: WRONG_NUMBER_OF_TYPE_ARGUMENTS
class D {
    operator fun getValue(a: Any?, b: Any?) = 1
    operator fun setValue(a: Any?, b: Any?, c: Int) {}
}
var y: Int by D()
    set(v): Unit<Int> {}
