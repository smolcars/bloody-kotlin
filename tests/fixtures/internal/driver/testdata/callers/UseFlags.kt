import settings.Flags.enabled
import settings.Flags.count as number
class Flags
fun main() {
    enabled = false
    number++
    number += 2
    check(!enabled && number == 3)
}
