// PLUGIN: parcelize
// JAVA: parcelize/java
package model

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

class Cache(val value: String)
@Parcelize
data class Note(
    val key: String,
    @IgnoredOnParcel val cache: Cache = Cache("fresh"),
    val count: Int
) : Parcelable

@kotlinx.android.parcel.Parcelize
sealed interface Row : Parcelable {
    data class Text(val title: String) : Row
}

@Parcelize
class Empty(@IgnoredOnParcel val cache: Cache = Cache("fresh")) : Parcelable

@Parcelize
class Payload(val fields: List<@kotlinx.parcelize.RawValue Any>?) : Parcelable

fun main() {
    val sentinel = Parcel()
    Empty().writeToParcel(sentinel, 0)
    check(sentinel.log() == "int(1)")
    val p = Parcel()
    p.writeParcelable(Note("abc", Cache("stale"), 4), 0)
    p.writeParcelable(Row.Text("row"), 0)
    p.writeParcelable(Empty(Cache("stale")), 0)
    p.writeParcelable(Payload(listOf(1, "a")), 0)
    p.writeInt(42)
    val result = p.readParcelable<Note>(Note::class.java.classLoader)!!
    check(result.key == "abc" && result.count == 4 && result.cache.value == "fresh")
    check(p.readParcelable<Row.Text>(Row.Text::class.java.classLoader) == Row.Text("row"))
    check(p.readParcelable<Empty>(Empty::class.java.classLoader)!!.cache.value == "fresh")
    check(p.readParcelable<Payload>(Payload::class.java.classLoader)!!.fields == listOf(1, "a"))
    check(p.readInt() == 42)
}
