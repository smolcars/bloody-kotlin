// MESSAGES:
// @Suppress hides an error only in what it annotates.
@DslMarker annotation class M
@M class Outer { fun a() {}; val p = 1 }
@M class Inner
fun outer(f: Outer.() -> Unit) = Outer().f()
fun inner(f: Inner.() -> Unit) = Inner().f()

fun before() { outer { inner { a(); p } } }
@Suppress("DSL_SCOPE_VIOLATION") fun hidden() { outer { inner { a(); p } } }
fun after() { outer { inner { a(); p } } }

class Members {
    @Suppress("DSL_SCOPE_VIOLATION") fun hidden() { outer { inner { a() } } }
    fun shown() { outer { inner { a() } } }
}

fun statements() {
    outer { inner { @Suppress("DSL_SCOPE_VIOLATION") a(); a() } }
    @Suppress("DSL_SCOPE_VIOLATION") outer { inner { a() } }
    outer { inner { a() } }
}

const val MISMATCH = "INITIALIZER_TYPE_MISMATCH"
const val NOTHING = "NOTHING"
@Suppress(MISMATCH) val hidden: Int = ""
@Suppress(NOTHING) val shown: Int = ""

object Constants {
    const val MISMATCH = "NOTHING"
    const val NOTHING = "INITIALIZER_TYPE_MISMATCH"
    @Suppress(MISMATCH) val shown: Int = ""
    @Suppress(NOTHING) val hidden: Int = ""
    class Nested { @Suppress(MISMATCH) val shown: Int = ""; @Suppress(NOTHING) val hidden: Int = "" }
}

class Companions {
    @Suppress(MISMATCH) val shown: Int = ""
    @Suppress(NOTHING) val hidden: Int = ""
    companion object { const val MISMATCH = "NOTHING"; const val NOTHING = "INITIALIZER_TYPE_MISMATCH" }
}
