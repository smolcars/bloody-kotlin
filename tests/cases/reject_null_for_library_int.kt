// A library's property that is declared as an `Int` takes no null, also beside one of Java's `Integer`.
// CASE: member
// REJECT: type mismatch: inferred type is Nothing? but Int was expected
fun main() {
    val library = lib.Library()
    library.platform = null
    library.x = null
}
// FILE: lib/Library.kt
package lib
class Library {
    var x: Int = java.lang.Integer.getInteger("missing", 5)
    var platform = java.lang.Integer.getInteger("missing", 5)
}

// CASE: top level
// REJECT: type mismatch: inferred type is Nothing? but Int was expected
fun main() {
    lib.platform = null
    lib.x = null
}
// FILE: lib/Library.kt
package lib
var x: Int = java.lang.Integer.getInteger("missing", 5)
var platform = java.lang.Integer.getInteger("missing", 5)

// CASE: nullable value
// REJECT: type mismatch: inferred type is Int? but Int was expected
fun main() {
    val none: Int? = null
    lib.Library().platform = none
    lib.Library().x = none
}
// FILE: lib/Library.kt
package lib
class Library {
    var x: Int = 5
    var platform = java.lang.Integer.getInteger("missing", 5)
}

// CASE: another type
// REJECT: type mismatch: inferred type is String but Int! was expected
fun main() { lib.Library().platform = "a" }
// FILE: lib/Library.kt
package lib
class Library { var platform = java.lang.Integer.getInteger("missing", 5) }

// CASE: extension
// REJECT: type mismatch: inferred type is Nothing? but Int was expected
import lib.*
fun main() {
    lib.Library().platform = null
    lib.Library().x = null
}
// FILE: lib/Library.kt
package lib
class Library
var Library.x: Int
    get() = java.lang.Integer.getInteger("missing", 5)
    set(value) {}
var Library.platform
    get() = java.lang.Integer.getInteger("missing", 5)
    set(value) {}
