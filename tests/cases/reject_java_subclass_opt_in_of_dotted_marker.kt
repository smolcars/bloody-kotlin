// REJECT: this class needs opt-in to inherit from 'Open'
// A Java class in a package asks for the opt-in to a marker with a dotted name.
// FILE: Markers.kt
package p
class Markers {
    @RequiresOptIn
    annotation class Risky
}
// FILE: p/Open.java
package p;
@kotlin.SubclassOptInRequired(markerClass = Markers.Risky.class)
public class Open {}
// FILE: Main.kt
import p.Open

class Below : Open()

fun main() {
    println(Below())
}
