// CASE: named arguments of Any's members
// NAMES:
// ONLY JETBRAINS: Main.kt:1:53: NONE_APPLICABLE
// ONLY JETBRAINS: Main.kt:1:80: NONE_APPLICABLE
// OTHER COLUMNS: Main.kt:1:66 Main.kt:1:93
fun f(a: Any, s: String) = a.equals(other = s) && a.toString(x = 1) == "" && s.hashCode(y = 2) == 0
// CASE: suspend function called with the wrong number of arguments
// NAMES:
// OTHER COLUMNS: Main.kt:3:6 Main.kt:4:6
suspend fun s(x: Int) {}
fun m() {
    s()
    s(1, 2)
}
// CASE: import of a package
// NAMES:
// OTHER COLUMNS: Main.kt:2:1 Main.kt:3:1 Main.kt:4:1 Main.kt:5:1
package a.b
import a
import a.b
import java.util
import nosuch
// CASE: return in expression body at
// NAMES:
// OTHER COLUMNS: Main.kt:2:1
fun f() = fun() = return 1
fun g() = return 42
// CASE: actual typealias not multiplatform
// NAMES:
// ONLY JETBRAINS: Main.kt:1:1: ACTUAL_TYPE_ALIAS_TO_NOTHING
actual typealias E01 = Nothing
// CASE: Char()
// NAMES:
// ONLY JETBRAINS: Main.kt:2:5: warning: RETURN_VALUE_NOT_USED
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun test() {
    Char()
    Char(65)
}
// CASE: typealias to dynamic
// NAMES:
typealias Dyn = dynamic
typealias L = List<dynamic>
// CASE: spread of an unresolved value
// NAMES:
fun foo(vararg x: Int) {}
fun bar(s: String) = intArrayOf()
fun test() {
    foo(*Unresolved)
    foo(*bar(Unresolved))
}
// CASE: signed literal and unsigned literal
// NAMES:
// ONLY JETBRAINS: Main.kt:2:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:3:8: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:4:7: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:5:9 Main.kt:6:9 Main.kt:7:10
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun t(u: UInt) {
    1 + 1u
    -1 - (1u)
    1.rem(1u)
    1 + u
    1 + 1uL
    1L + 1u
    1 < 1u
}
// CASE: named arguments of built-in members
// NAMES:
// ONLY JETBRAINS: Main.kt:10:9: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:4:11: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:5:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:7:7: warning: RETURN_VALUE_NOT_USED
// ONLY JETBRAINS: Main.kt:8:10: warning: RETURN_VALUE_NOT_USED
// OTHER COLUMNS: Main.kt:10:24 Main.kt:2:27 Main.kt:4:20 Main.kt:5:17 Main.kt:6:17 Main.kt:7:16 Main.kt:8:19 Main.kt:9:19
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
fun t(x: Int) {
    "abc".substring(zzz = 1)
    "abc".substring(endIndex = 1)
    "abc".get(zz = 1)
    1.plus(zz = 1)
    x.plus(zz = 1)
    1.shl(zz = 1)
    true.and(zz = false)
    "a".plus(zz = 1)
    'a'.compareTo(zz = 'b')
    "abc".substring(endIndex = 2, startIndex = 1)
}
// CASE: nameless param arg
// NAMES:
// OTHER COLUMNS: Main.kt:3:53
fun normalParams(first: Int, , third: Char) {}
fun useSite() {
    normalParams(first = 42, `<no name provided>` = "str", third = 'c')
}
// CASE: star import of a package of packages
// NAMES:
// OTHER COLUMNS: Main.kt:2:1
import java.*
import nope.*
// CASE: same capture through a Java method
// NAMES:
import java.util.concurrent.atomic.AtomicReference
fun f(r: AtomicReference<*>, s: AtomicReference<*>) {
    r.set(r.get())
    r.set(s.get())
}
// CASE: index of an unresolved name
// NAMES:
// ONLY JETBRAINS: Main.kt:2:5: warning: RETURN_VALUE_NOT_USED
fun f(i: Int, j: Int) {
    unknown[i, j]
}
// CASE: toString with an argument on null
// NAMES:
// ONLY OURS: Main.kt:3:11: warning: RETURN_VALUE_NOT_USED
fun f(x: Int?) {
    if (x == null) {
        x.toString("")
    }
}
// CASE: try nullable write
// NAMES:
// ONLY OURS: Main.kt:3:32: SYNTAX
// OTHER COLUMNS: Main.kt:3:32
fun len(old: String?, other: String?): Int {
var s = old
if (s == null) { s = "a"; try { 
