// PLUGIN: parcelize
// JAVA: parcelize/java
// `Unit` and `Unit?` are written as any other object. Lists are empty here, since
// kotlinc's code for one with an object never ends.
package app

import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Optional(val saved: Unit? = null) : Parcelable

@Parcelize
data class Plain(val saved: Unit, val number: Int = 3) : Parcelable

@Parcelize
data class InCollections(val list: List<Unit>, val some: List<Unit?>, val map: Map<String, Unit?>, val array: Array<Unit?>) : Parcelable {
    override fun toString() = "$list $some $map ${array.contentToString()}"
}

@Parcelize
data class InPair(val pair: Pair<Unit, Unit?>?, val next: Optional?) : Parcelable

fun both(value: Parcelable) {
    val parcel = Parcel()
    value.writeToParcel(parcel, 0)
    val creator = value.javaClass.getField("CREATOR").get(null) as Parcelable.Creator<*>
    println("$value ${parcel.log()} ${creator.createFromParcel(parcel)}")
}

fun main() {
    both(Optional())
    both(Optional(Unit))
    both(Plain(Unit))
    both(InCollections(listOf(), listOf(), mapOf("a" to null, "b" to Unit), arrayOf(null, Unit)))
    both(InPair(null, null))
    both(InPair(Unit to null, Optional(Unit)))
}
