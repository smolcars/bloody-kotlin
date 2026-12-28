// FILE: lib/Old.kt
package lib
class Session
open class Decl
@Deprecated("moved", level = DeprecationLevel.HIDDEN)
context(s: Session) val Decl.symbol: String get() = "old"
// FILE: lib/New.kt
package lib
context(s: Session) val Decl.symbol: String get() = "new"
// FILE: Main.kt
import lib.Decl
import lib.Session
import lib.symbol

fun main() {
    with(Session()) { println(Decl().symbol) }
}
