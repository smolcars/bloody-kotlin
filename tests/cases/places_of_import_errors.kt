// CASE: names that mean nothing, are hidden or can't be imported
// NAMES:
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
import java.util.List
import java.lang.Integer as Boxed
import kotlin.jvm.functions.Function0
import java.util.Map.*
import lib.plus as minus
import lib.Ob.times as div
val a = 1
// FILE: lib/Lib.kt
package lib
object Ob { operator fun Int.times(s: String) = 1 }
operator fun Int.plus(s: String) = 1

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
