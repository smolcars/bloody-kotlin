// CASE: without
// NAMES: -Xmulti-platform
// FILE: hidden/base.kt
interface Base
// FILE: lib/lib.kt
interface Visible
class Lib : Visible, Base
// FILE: Main.kt
fun Lib.use(lib: Lib): Lib = lib
// CASE: missing supertype
// NAMES: -Xmulti-platform -Xseparate-kmp-compilation
// FILE: hidden/base.kt
interface Base
// FILE: lib/lib.kt
interface Visible
class Lib : Visible, Base
// FILE: Main.kt
fun Lib.use(lib: Lib): Lib = lib
// CASE: message about the missing supertype
// REJECT: cannot access 'Base'
// OPTIONS: -Xmulti-platform -Xseparate-kmp-compilation
// FILE: hidden/base.kt
interface Base
// FILE: lib/lib.kt
interface Visible
class Lib : Visible, Base
// FILE: Main.kt
fun Lib.use(lib: Lib): Lib = lib
