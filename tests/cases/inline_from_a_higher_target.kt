// LIBRARY OPTIONS: -jvm-target 11
// Bytecode for JVM 11 isn't inlined into a program for 1.8.
// CASE: into 1.8
// NAMES: -jvm-target 1.8
// FILE: lib/lib.kt
package a

inline fun twice(f: () -> String) = f() + f()

@PublishedApi internal var stored = 0

var count: Int
    inline get() = stored + 1
    set(v) { stored = v }

class C {
    inline val name: String get() = "c"
}
// FILE: Main.kt
import a.*

fun main() {
    count = 1 // the setter isn't inline
    val x = twice { "x" }
    val n = count
    println(x + n + C().name)
}
// CASE: into 11
// OPTIONS: -jvm-target 11
// FILE: lib/lib.kt
package a

inline fun twice(f: () -> String) = f() + f()

@PublishedApi internal var stored = 0

var count: Int
    inline get() = stored + 1
    set(v) { stored = v }

class C {
    inline val name: String get() = "c"
}
// FILE: Main.kt
import a.*

fun main() {
    count = 1 // the setter isn't inline
    val x = twice { "x" }
    val n = count
    println(x + n + C().name)
}
// CASE: message
// REJECT: cannot inline bytecode built with JVM target 11 into bytecode that is being built with JVM target 1.8
// OPTIONS: -jvm-target 1.8
// FILE: lib/lib.kt
package a

inline fun twice(f: () -> String) = f() + f()

@PublishedApi internal var stored = 0

var count: Int
    inline get() = stored + 1
    set(v) { stored = v }

class C {
    inline val name: String get() = "c"
}
// FILE: Main.kt
import a.*

fun main() {
    count = 1 // the setter isn't inline
    val x = twice { "x" }
    val n = count
    println(x + n + C().name)
}
// CASE: a noinline parameter of an inline setter
// REJECT: cannot inline bytecode built with JVM target 11 into bytecode that is being built with JVM target 1.8
// OPTIONS: -jvm-target 1.8
// FILE: lib/lib.kt
package a

inline var kept: () -> Unit
    get() = {}
    set(noinline f) { f() }
// FILE: Main.kt
import a.kept

fun main() {
    kept = { println("OK") }
}
