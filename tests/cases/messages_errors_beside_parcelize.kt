// PLUGIN: parcelize
// MESSAGES:
// The plugin's functions are at the position of their class. Errors in the code around them keep their own.
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.*

val plain = "not a constant"

@Suppress(plain) fun before() = 1

@Parcelize
data class Item(
    val id: Int,
    @Suppress(plain) val name: String = "a",
) : Parcelable {
    @Suppress(plain) val length get() = name.length
    fun body(): Int {
        @Suppress(plain) val inside = id
        return inside
    }
    companion object { fun make() = 1; @Suppress(plain) fun other() = Item(1) }
}

@Parcelize class OnOneLine(val n: Int) : Parcelable { @Suppress(plain) fun f() = n }

object Written : Parceler<Item> {
    override fun Item.write(parcel: Parcel, flags: Int) = parcel.writeInt(id)
    @Suppress(plain) override fun create(parcel: Parcel) = Item(parcel.readInt())
}

@Parcelize object Single : Parcelable {
    @Suppress(plain) fun f() = 1
}

@Suppress(plain) fun after() = 1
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
