// FILE: core.kt
package app.core

import lib.Buffer

@Deprecated("Use lib.Buffer")
typealias Buffer = lib.Buffer

fun Buffer.canRead(): Boolean = true
// FILE: lib.kt
package lib

open class Buffer {
    companion object {
        fun create(): Buffer = Buffer()
    }
}
// FILE: same.kt
// The file is in the package of the deprecated typealias Buffer, but imports
// the class lib.Buffer, which the simple name then names: Buffer.create()
// calls its companion's function without a warning, as kotlinx-datetime's
// Instant.fromEpochSeconds does.
package app.core

import lib.Buffer

fun created(): Buffer = Buffer.create()
val companion = Buffer
// FILE: use.kt
// The warnings kotlinc 2.5.0 reports below, as TestWarningsAliasImport reads them.
// The file imports the class lib.Buffer, which another package's deprecated
// typealias of the same name expands to: its constructor calls name the class,
// not the typealias, as in Ktor's ktor-io.
package app

import app.core.canRead
import lib.Buffer

class Channel : Buffer() {
    private val read = Buffer()
    fun ok() = read.canRead()
}

fun newBuffer(): Buffer = Buffer()
// NAMES:
