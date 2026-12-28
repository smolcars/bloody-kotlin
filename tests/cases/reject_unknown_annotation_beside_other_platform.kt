// REJECT: unresolved reference: Unknown
// An import of another platform's annotations doesn't make every name an annotation.
import kotlin.js.*

@Unknown
fun main() {}
