// PLUGIN: parcelize
// REJECT: must be an object
// @WriteWith, unlike @TypeParceler, takes an object only.
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.*

class Key(val v: Int)

class ByClass : Parceler<Key> {
    override fun Key.write(parcel: Parcel, flags: Int) = parcel.writeInt(v)
    override fun create(parcel: Parcel) = Key(parcel.readInt())
}

@Parcelize
data class Keys(val key: @WriteWith<ByClass> Key) : Parcelable
// FILE: android/os/Parcel.java
package android.os;
public final class Parcel {
    private final java.util.ArrayDeque<Object> values = new java.util.ArrayDeque<>();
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
