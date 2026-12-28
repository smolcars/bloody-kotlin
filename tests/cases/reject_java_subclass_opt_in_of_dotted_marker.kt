// REJECT: this class needs opt-in to inherit from 'Open'
// A Java class asks for the opt-in to a marker with a dotted name.
// FILE: Markers.kt
class Markers {
    @RequiresOptIn
    annotation class Risky
}
// FILE: Open.java
@kotlin.SubclassOptInRequired(markerClass = Markers.Risky.class)
public class Open {}
// FILE: Main.kt
class Below : Open()

fun main() {
    println(Below())
}
