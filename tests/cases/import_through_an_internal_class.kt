// NAMES:
// The class that an import goes through is as invisible in the second import as in the first, which loads it.
import lib.Hidden.A
import lib.Hidden.B
import lib.Hidden.*
import lib.Open.C
val c: C? = null
// FILE: lib/Hidden.kt
package lib
internal class Hidden {
    class A
    class B
}
class Open {
    class C
}
