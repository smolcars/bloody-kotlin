// REJECT: the marker is that of package p, not something of the type parameter p
// FILE: p/Marker.java
package p;

@kotlin.RequiresOptIn
public @interface Marker {}
// FILE: q/Box.java
package q;

@kotlin.SubclassOptInRequired(markerClass = p.Marker.class)
public class Box<p> {}
// FILE: Main.kt
class Below : q.Box<String>()

fun main() {
    println(Below())
}
