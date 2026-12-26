// PLUGIN: parcelize
// @TypeParceler takes a class that isn't an object. It has no INSTANCE, so
// that writing or reading a value with it fails when the program runs, but
// everything else works.
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.TypeParceler
import kotlinx.parcelize.WriteWith
import kotlinx.parcelize.parcelableCreator

data class Key(val v: Int)

class ByClass : Parceler<Key> {
    override fun Key.write(parcel: Parcel, flags: Int) = parcel.writeInt(v)
    override fun create(parcel: Parcel) = Key(parcel.readInt())
}

object ByObject : Parceler<Key> {
    override fun Key.write(parcel: Parcel, flags: Int) = parcel.writeInt(v + 100)
    override fun create(parcel: Parcel) = Key(parcel.readInt() - 100)
}

@Parcelize
@TypeParceler<Key, ByClass>
data class Keys(val first: Int, val key: Key?, val more: List<Key>) : Parcelable

@Parcelize
@TypeParceler<Key, ByClass>
data class Named(val key: @WriteWith<ByObject> Key) : Parcelable

@Parcelize
data class OnProperty(@TypeParceler<Key, ByObject> val a: Key, @TypeParceler<Key, ByClass> val b: Key) : Parcelable

@Parcelize
@TypeParceler<Key, InJava>
data class Java(val key: Key) : Parcelable

inline fun <reified T : Parcelable> both(value: T) {
    val parcel = Parcel()
    try {
        value.writeToParcel(parcel, 0)
        println("$value ${parcel.values} ${parcelableCreator<T>().createFromParcel(parcel)}")
    } catch (e: NoSuchFieldError) {
        println("$value ${parcel.values} ${e.message}")
    }
}

fun main() {
    both(Keys(1, null, listOf()))
    both(Keys(2, Key(3), listOf()))
    both(Keys(4, null, listOf(Key(5))))
    both(Named(Key(6)))
    both(OnProperty(Key(7), Key(8)))
    both(Java(Key(9)))
}
// FILE: InJava.java
public class InJava implements kotlinx.parcelize.Parceler<Key> {
    public static final InJava INSTANCE = new InJava();
    public void write(Key key, android.os.Parcel parcel, int flags) { parcel.writeInt(-key.getV()); }
    public Key create(android.os.Parcel parcel) { return new Key(-parcel.readInt()); }
    public Key[] newArray(int size) { return new Key[size]; }
}
// FILE: android/os/Parcel.java
package android.os;
public final class Parcel {
    public final java.util.ArrayDeque<Object> values = new java.util.ArrayDeque<>();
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
