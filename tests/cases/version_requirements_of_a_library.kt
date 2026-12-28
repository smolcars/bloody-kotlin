// LIBRARY OPTIONS: -Xallow-kotlin-package
// NAMES:
// ONLY OURS: Main.kt:11:5: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:12:5: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:14:12: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:16:7: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:17:7: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:18:12: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:4:5: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:6:11: UNRESOLVED_REFERENCE
// ONLY OURS: Main.kt:8:5: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY OURS: Main.kt:9:5: warning: VERSION_REQUIREMENT_DEPRECATION
// ONLY JETBRAINS: Main.kt:6:5: UNRESOLVED_REFERENCE
// FILE: lib/lib.kt
@file:Suppress("INVISIBLE_REFERENCE", "INVISIBLE_MEMBER")
package lib

import kotlin.internal.RequireKotlin
import kotlin.internal.RequireKotlinVersionKind

@RequireKotlin("2.6", level = DeprecationLevel.WARNING)
fun warn() {}

@RequireKotlin("2.6", message = "needs new things", level = DeprecationLevel.ERROR)
fun err() {}

@RequireKotlin("2.6", level = DeprecationLevel.HIDDEN)
fun hidden() {}

@RequireKotlin("2.4")
fun met() {}

@RequireKotlin("2.6", versionKind = RequireKotlinVersionKind.API_VERSION, level = DeprecationLevel.WARNING)
fun api() {}

@RequireKotlin("2.5.20", versionKind = RequireKotlinVersionKind.COMPILER_VERSION, level = DeprecationLevel.WARNING)
fun compiler() {}

@RequireKotlin("2.5.0", versionKind = RequireKotlinVersionKind.COMPILER_VERSION)
fun compilerMet() {}

@RequireKotlin("2.6", level = DeprecationLevel.WARNING)
class C

@RequireKotlin("2.6", level = DeprecationLevel.WARNING)
val p = 1

@RequireKotlin("2.6", level = DeprecationLevel.ERROR)
var q = 1

@RequireKotlin("2.6", level = DeprecationLevel.WARNING)
typealias TA = String

// A constructor's own requirement, which kotlinc doesn't report.
class D @RequireKotlin("2.6", level = DeprecationLevel.WARNING) constructor()

class M {
    @RequireKotlin("2.6", level = DeprecationLevel.WARNING)
    fun member() {}

    @RequireKotlin("2.6", level = DeprecationLevel.WARNING)
    val prop = 1
}
// FILE: Main.kt
import lib.*

fun use(m: M) {
    warn()
    err()
    hidden()
    met()
    api()
    compiler()
    compilerMet()
    C()
    p
    q = 2
    val t: TA = ""
    D()
    m.member()
    m.prop
    val c: C? = null
}

@Suppress("VERSION_REQUIREMENT_DEPRECATION")
fun suppressed() = warn()
