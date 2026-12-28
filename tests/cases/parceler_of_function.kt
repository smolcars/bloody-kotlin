// PLUGIN: parcelize
// A parceler for a function type, which needs parentheses where it can be null.
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.TypeParceler
import kotlinx.parcelize.WriteWith
import kotlinx.parcelize.parcelableCreator

object ByResult : Parceler<() -> Int> {
    override fun (() -> Int).write(parcel: Parcel, flags: Int) = parcel.writeInt(this())
    override fun create(parcel: Parcel): () -> Int {
        val result = parcel.readInt()
        return { result }
    }
}

object OrNothing : Parceler<(() -> Int)?> {
    override fun (() -> Int)?.write(parcel: Parcel, flags: Int) = parcel.writeInt(if (this == null) -1 else this())
    override fun create(parcel: Parcel): (() -> Int)? {
        val result = parcel.readInt()
        return if (result < 0) null else ({ result })
    }
}

@Parcelize
class Named(val f: @WriteWith<ByResult> () -> Int, val g: @WriteWith<OrNothing> (() -> Int)?) : Parcelable

@Parcelize
@TypeParceler<() -> Int, ByResult>
class ForAll(val f: () -> Int, val all: List<() -> Int>, val byName: Map<String, () -> Int>) : Parcelable

inline fun <reified T : Parcelable> copy(value: T): T {
    val parcel = Parcel()
    value.writeToParcel(parcel, 0)
    println(parcel.values)
    return parcelableCreator<T>().createFromParcel(parcel)
}

fun main() {
    val a = copy(Named({ 1 }, { 2 }))
    println("${a.f()} ${a.g?.invoke()}")
    println(copy(Named({ 3 }, null)).g)
    val b = copy(ForAll({ 4 }, listOf({ 5 }, { 6 }), mapOf("a" to { 7 })))
    println("${b.f()} ${b.all.map { it() }} ${b.byName.mapValues { it.value() }}")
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
