// FILE: lib/Flags.kt
package settings
object Flags {
    @JvmField var enabled = true
    @JvmField var count = 0
    @JvmField val fixed = 3
}
// FILE: Main.kt
// CASE: var
import settings.Flags.enabled
import settings.Flags.count as number
class Flags
fun main() {
    enabled = false
    number++
    number += 2
    check(!enabled && number == 3)
}
// CASE: val
// REJECT: val cannot be reassigned
import settings.Flags.fixed
fun change() { fixed = 1 }
