// PLUGIN: parcelize
// The ways to name Parcelize's annotations, and a sealed class whose subclasses it
// makes Parcelable.
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize as Stored
import shapes.Shape
import shapes.Shape.Flat as Even

@Stored
data class Renamed(val a: Int) : Parcelable

@kotlinx.parcelize.Parcelize
class Qualified<A, B>(val b: Int, @IgnoredOnParcel val c: String = "default", val d: String) : Parcelable {
    override fun toString() = "Qualified($b, $c, $d)"
}

class Outer {
    @Stored
    class Nested(val `odd name`: String?) : Parcelable {
        override fun toString() = "Nested(${`odd name`})"
    }
}

fun both(value: Parcelable) {
    val parcel = Parcel()
    value.writeToParcel(parcel, 0)
    val written = "${parcel.values}"
    val creator = value.javaClass.getField("CREATOR").get(null) as Parcelable.Creator<*>
    val array = creator.newArray(2)
    println("$value ${value.describeContents()} $written ${creator.createFromParcel(parcel)} ${array.javaClass.simpleName} ${array.size}")
}

fun main() {
    both(Renamed(1))
    both(Qualified<Int, String>(2, "given", "three"))
    both(Outer.Nested("four"))
    both(Outer.Nested(null))
    both(Shape.Round(5))
    both(Even.Square(6))
    both(shapes.Loose("seven"))
    both(shapes.Point)
}
// FILE: Shapes.kt
package shapes

import android.os.Parcelable
import kotlinx.parcelize.*

@Parcelize
sealed class Shape : Parcelable {
    data class Round(val r: Int) : Shape()

    @Parcelize
    sealed interface Flat : Parcelable {
        data class Square(val side: Int) : Flat
    }
}

data class Loose(val name: String) : Shape()

object Point : Shape() {
    override fun toString() = "Point"
}
// FILE: android/os/Parcel.java
package android.os;
public final class Parcel {
    public final java.util.LinkedList<Object> values = new java.util.LinkedList<>();
    public void writeInt(int v) { values.add(v); }
    public int readInt() { return (Integer) values.remove(); }
    public void writeString(String v) { values.add(v); }
    public String readString() { return (String) values.remove(); }
}
// FILE: android/os/Parcelable.java
package android.os;
public interface Parcelable {
    int describeContents();
    void writeToParcel(Parcel dest, int flags);
    interface Creator<T> { T createFromParcel(Parcel source); T[] newArray(int size); }
}
