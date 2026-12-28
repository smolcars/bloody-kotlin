// PLUGIN: parcelize
// JAVA: parcelize/java
// OPTIONS: -P plugin:org.jetbrains.kotlin.parcelize:additionalAnnotation=sample.Mark -P plugin:org.jetbrains.kotlin.parcelize:additionalAnnotation=sample.More
package sample

import android.os.Parcel
import android.os.Parcelable
import sample.Mark as Alias

annotation class Mark
annotation class More

typealias Value = kotlinx.parcelize.RawValue
@More data class Bag(val items: @Value HashMap<String, Any>?) : Parcelable

@Alias data class Item(val title: String) : Parcelable
@More sealed interface Entry : Parcelable {
    data class Code(val id: Int) : Entry
}

fun main() {
    val parcel = Parcel()
    parcel.writeParcelable(Item("test"), 0)
    parcel.writeParcelable(Entry.Code(7), 0)
    parcel.writeParcelable(Bag(hashMapOf("count" to 3)), 0)
    check(parcel.readParcelable<Item>(Item::class.java.classLoader) == Item("test"))
    check(parcel.readParcelable<Entry.Code>(Entry.Code::class.java.classLoader) == Entry.Code(7))
    check(parcel.readParcelable<Bag>(Bag::class.java.classLoader)!!.items?.get("count") == 3)
}
