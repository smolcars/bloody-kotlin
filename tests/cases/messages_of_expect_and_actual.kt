// expect_and_actual has kotlinc's names for these errors.
// CASE: other return type
// REJECT: the return type of actual function 'k' is different
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect fun k(): String
// FILE: Main.kt
actual fun k() = 1
// CASE: no actual declaration
// REJECT: expected 'k' has no actual declaration
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect fun k(): String
// FILE: Main.kt
fun main() {}
// CASE: nested typealias
// REJECT: actual typealias 'E' has a nested typealias
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
open class IBase {
    typealias A = String
    open fun foo(a: A) {}
}
expect class Base : IBase {
    override fun foo(a: IBase.A)
}
expect class E {
    class I
}
// FILE: Main.kt
actual class Base : IBase() {
    actual override fun foo(a: String) {}
}
class K {
    typealias I = Int
}
actual typealias E = K
// CASE: get and charAt of a Java class
// REJECT: 'get' has several compatible actual declarations
// OPTIONS: -Xmulti-platform -Xfragments=common,jvm -Xfragment-refines=jvm:common -Xfragment-sources=common:$SRC/common.kt,jvm:$SRC/Main.kt -Xexpect-actual-classes
// FILE: common.kt
expect abstract class B() {
    fun get(index: Int): Char
}
// FILE: Main.kt
actual abstract class B : A()
// FILE: A.java
abstract public class A implements CharSequence {
    public final int length() { return 0; }
    public char charAt(int index) { return ' '; }
    public char get(int index) { return 'X'; }
}
