// CASE: names that mean nothing, are hidden or can't be imported
// NAMES:
// ONLY OURS: Main.kt:21:27: UNRESOLVED_IMPORT
// ONLY JETBRAINS: Main.kt:21:27: INVISIBLE_REFERENCE
import lib.Missing
import lib.missing.Foo
import lib.missing.Foo.bar
import unknown
import unknown.Foo
import missing.*
import lib.missing.*
import lib.missing.more.*
import java.util.Missing
import java.missing.Missing
import lib.Open.missing
import lib.Open.C.missing.more
import lib.Open.Companion.missing
import lib.Ob.v.*
import lib.of.*
import lib
import lib.Open.m
import java.lang.String.hashCode
import lib.Open.P.Q
import lib.Open.P.*
import lib.Open.Companion.w
import lib.PC.Companion.v
import lib.PC.Companion.*
import lib.Ob.*
import lib.Al.m
import lib.Al.C
import lib.Al.missing
import  lib . Open . /* c */ P .Q as Spaced
import lib.`Open`.`P`.Q as Quoted
val a = 1
// FILE: lib/Lib.kt
package lib
class Open { class C; private class P { class Q }; companion object { val v = 1; private val w = 2 }; val m = 1 }
class PC { private companion object { val v = 1 } }
object Ob { val v = 1 }
typealias Al = Open
fun of() = 1

// CASE: names that two imports give
// NAMES:
import lib.Open as Z
import lib.Ob as Z
import lib.Open
import lib.more.Open
import lib.Other as Other
import lib.more.Other as Other
val a = 1
// FILE: lib/Lib.kt
package lib
class Open
class Other
object Ob
// FILE: lib/More.kt
package lib.more
class Open
class Other

// CASE: Java classes with a Kotlin one, and operators with another name
// NAMES:
import f
import java.util.List
import java.lang.Integer as Boxed
import kotlin.jvm.functions.Function0
import java.util.Map.*
import java.util.Map.Entry.*
import java.util.concurrent.TimeUnit.*
import lib.plus as minus
import lib.Ob.times as div
import java.util.Map.Entry
import java.util.Set
val a = 1
// FILE: own/F.kt
fun f() = 1
// FILE: lib/Lib.kt
package lib
object Ob { operator fun Int.times(s: String) = 1 }
operator fun Int.plus(s: String) = 1

// CASE: a deprecated class
// NAMES:
import lib.Old
import lib.Old.Nested
import lib.Old.Nested.*
import lib.Old.Nested.Inner
import lib.Old.*
val a = 1
// FILE: lib/Lib.kt
package lib
@Deprecated("") class Old { class Nested { class Inner } }

// CASE: a class whose deprecation is an error
// NAMES:
import lib.Gone
import lib.Gone.Nested
import lib.Gone.Nested.*
import lib.Gone.Nested.Inner
import lib.Gone.*
val a = 1
// FILE: lib/Lib.kt
package lib
@Deprecated("", level = DeprecationLevel.ERROR) class Gone { class Nested { class Inner } }

// CASE: deprecated classes and markers of an opt-in
// NAMES:
import lib.Old
import lib.Old.Nested
import lib.Old.Nested.*
import lib.Gone.Nested as GoneNested
import lib.Marker
import lib.Marker.Nested as InMarker
import lib.Marker.*
val a = 1
// FILE: lib/Lib.kt
package lib
@Deprecated("") class Old { class Nested { class Inner } }
@Deprecated("", level = DeprecationLevel.ERROR) class Gone { class Nested }
@RequiresOptIn annotation class Marker { class Nested }

// CASE: typealiases, built-in types and names in backticks in a path
// NAMES:
import `java.missing.Foo`
import `lib.Al.m`
import `lib.Open`.m
import lib.`a.b`.c
import lib.Al.C.missing
import lib.Al.C.*
import lib.Al.missing.more
import lib.Al.missing.*
import kotlin.Int.missing
import kotlin.Int.missing.more
import kotlin.Missing.more
import lib.Open.P.`a$b`.Q
import lib.Open.P.`a$b`.*
import lib.`Name$d`.missing
import lib.`Name$d`.missing.more
val a = 1
// FILE: lib/Lib.kt
package lib
class Open { class C; private class P { class `a$b` { class Q } }; val m = 1 }
class `Name$d`
typealias Al = Open

// CASE: a library's hidden class around others
// NAMES:
import lib.Outer.Hidden.Nested
import lib.Outer.Hidden.Nested.Inner
import lib.Outer.Hidden.Nested.*
import lib.Outer.Hidden.v
import lib.Outer.Hidden.Companion.v
import lib.Outer.Hidden.Companion.*
import lib.Outer.Hidden
import lib.JOuter.Hidden.Nested
import lib.JOuter.Hidden.Nested.f
import lib.JOuter.Hidden.Nested.*
import lib.JOuter.Hidden.f
val a = 1
// FILE: lib/Lib.kt
package lib
class Outer { private class Hidden { class Nested { class Inner }; companion object { val v = 1 } } }
// FILE: lib/JOuter.java
package lib;
public class JOuter { static class Hidden { public static int f() { return 1; } public static class Nested { public static int f() { return 1; } } } }

// CASE: typealiases, built-in types and names in backticks in a path, in one module
// NAMES:
import `java.missing.Foo`
import `lib.Al.m`
import `lib.Open`.m
import lib.`a.b`.c
import lib.Al.C.missing
import lib.Al.C.*
import lib.Al.missing.more
import lib.Al.missing.*
import kotlin.Int.missing
import kotlin.Int.missing.more
import kotlin.Missing.more
import lib.Open.P.`a$b`.Q
import lib.Open.P.`a$b`.*
import lib.`Name$d`.missing
import lib.`Name$d`.missing.more
val a = 1
// FILE: own/Lib.kt
package lib
class Open { class C; private class P { class `a$b` { class Q } }; val m = 1 }
class `Name$d`
typealias Al = Open

// CASE: a hidden class of the same module around others
// NAMES:
import lib.Outer.Hidden.Nested
import lib.Outer.Hidden.Nested.Inner
import lib.Outer.Hidden.Nested.*
import lib.Outer.Hidden.v
import lib.Outer.Hidden.Companion.v
import lib.Outer.Hidden.Companion.*
import lib.Outer.Hidden
import lib.JOuter.Hidden.Nested
import lib.JOuter.Hidden.Nested.f
import lib.JOuter.Hidden.Nested.*
import lib.JOuter.Hidden.f
val a = 1
// FILE: own/Lib.kt
package lib
class Outer { private class Hidden { class Nested { class Inner }; companion object { val v = 1 } } }
// FILE: own/JOuter.java
package lib;
public class JOuter { static class Hidden { public static int f() { return 1; } public static class Nested { public static int f() { return 1; } } } }

// CASE: members of a library's classes through typealiases
// NAMES:
// ONLY OURS: Main.kt:17:12: UNRESOLVED_IMPORT
// ONLY OURS: Main.kt:18:12: UNRESOLVED_IMPORT
// ONLY JETBRAINS: Main.kt:17:12: INVISIBLE_REFERENCE
// ONLY JETBRAINS: Main.kt:17:16: CANNOT_BE_IMPORTED
// ONLY JETBRAINS: Main.kt:18:12: INVISIBLE_REFERENCE
import lib.ObAl.v
import lib.ObAl.missing
import lib.ObAl.*
import lib.Strs.missing
import lib.Strs.missing.more
import lib.Strs.*
import lib.Al.C.Inner
import lib.Al.C as AliasC
import lib.Al.*
import missing.*
import missing.*
import lib.Ob.*
import lib.Ob.*
import java.util.HashMap.Node.x
import java.util.HashMap.Node.*
import lib.E.FIRST.*
import lib.Hid.m
import lib.Hid.*
val a = f()
// FILE: lib/Lib.kt
package lib
object Ob { val v = 1; fun f() = v }
open class Open { class C { class Inner }; val m = 1 }
enum class E { FIRST }
typealias ObAl = Ob
typealias Strs = List<String>
typealias Al = Open
private typealias Hid = Open

// CASE: members of the module's classes through typealiases
// NAMES:
import lib.ObAl.v
import lib.ObAl.missing
import lib.ObAl.*
import lib.Strs.missing
import lib.Strs.missing.more
import lib.Strs.*
import lib.Al.C.Inner
import lib.Al.C as AliasC
import lib.Al.*
import lib.MarkerAl.Nested
import lib.MarkerAl.*
import missing.*
import missing.*
import lib.Ob.*
import lib.Ob.*
import java.util.HashMap.Node.x
import java.util.HashMap.Node.*
import lib.E.FIRST.*
import lib.Hid.m
import lib.Hid.C
import lib.Hid.*
val a = f()
// FILE: own/Lib.kt
package lib
object Ob { val v = 1; fun f() = v }
open class Open { class C { class Inner }; val m = 1 }
enum class E { FIRST }
@RequiresOptIn annotation class Marker { class Nested }
typealias ObAl = Ob
typealias Strs = List<String>
typealias Al = Open
typealias MarkerAl = Marker
private typealias Hid = Open

// CASE: a star import of a library's object alone
// NAMES:
import lib.Ob.*
val a = f() + v
// FILE: lib/Lib.kt
package lib
object Ob { val v = 1; fun f() = v }

// CASE: a star import through a typealias whose name in backticks starts with a dot
// NAMES:
import `.Own`.*
typealias Own = More
enum class More { GREEN }
val a = GREEN

// CASE: private typealiases of the same file
// NAMES:
package p
import p.C.Colors.*
import p.C.Ints.max
import p.Own.*
import p.Own.GREEN
class C { private typealias Colors = Color; private typealias Ints = java.lang.Math }
private typealias Own = More
enum class Color { RED }
enum class More { GREEN, BLUE }
val a = listOf(RED, GREEN, BLUE)

// CASE: private members of an object in another file
// NAMES:
import p.Ob.v
import p.Ob.f
import p.Ob.both
import p.Ob.extended
import p.Ob.property
import p.Ob.A
import p.Ob.B
import p.Ob.inherited
import p.Host.Companion.v
import p.Host.Companion.f
val a: A? = null
val b: B? = null
// FILE: own/P.kt
package p
open class Base { private val inherited = 1 }
object Ob : Base() {
    private val v = 1
    private fun f() = v
    private fun both() = v
    fun both(i: Int) = i
    private fun Int.extended() = v
    private val Int.property get() = v
    class A(val n: Int)
    private fun A() = v
    class B
    fun B(i: Int) = i
}
class Host { companion object { private val v = 1; private fun f() = v } }

// CASE: private members of an object in the same file
// NAMES:
import Ob.v
import Ob.f
object Ob { private val v = 1; private fun f() = v }
val a = 1

// CASE: star imports through typealiases
// NAMES:
import p.I.*
import p.S.*
import p.F.*
import p.Of.*
import p.Of.*
import p.Colors.*
import p.Colors.*
import lib.LibraryOf.*
import lib.LibraryOf.*
val a = f() + g()
val b = RED
val c: Inside? = null
val d: InLibrary? = null
// FILE: own/P.kt
package p
typealias I = Int
typealias S = String
typealias F = () -> Unit
typealias Of = J
typealias Colors = Color
enum class Color { RED; class Inside }
// FILE: own/J.java
package p;
public class J { public static int f() { return 1; } public static class Inside {} }
// FILE: lib/Lib.kt
package lib
typealias LibraryOf = K
// FILE: lib/K.java
package lib;
public class K { public static int g() { return 1; } public static class InLibrary {} }

// CASE: a nested class through a library's typealias
// NAMES:
import lib.Al.C
import lib.Al.D
import other.D
val a: C? = null
val b: D? = null
// FILE: lib/Lib.kt
package lib
class Open { class C; class D }
typealias Al = Open
// FILE: lib/Other.kt
package other
class D
