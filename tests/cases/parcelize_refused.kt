// PLUGIN: parcelize
// JAVA: parcelize/java
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

object P : kotlinx.parcelize.Parceler<Int> {
    override fun create(parcel: Parcel) = parcel.readInt()
    override fun Int.write(parcel: Parcel, flags: Int) = parcel.writeInt(this)
}

abstract class Q : kotlinx.parcelize.Parceler<Int>

@Parcelize
// CASE: ignored constructor property
// UNSUPPORTED: an ignored parcel property needs a default value
class A(@kotlinx.parcelize.IgnoredOnParcel val number: Int) : Parcelable
// CASE: value class
// REJECT: parcelize can't write a property of type V
class A(val x: V) : Parcelable

@JvmInline
value class V(val n: Int)
// CASE: data class with a private constructor
// REJECT: parcelize can't write a property of type D
class A(val x: @kotlinx.parcelize.DataClass D) : Parcelable

data class D private constructor(val n: Int)
// CASE: Any
// REJECT: parcelize can't write a property of type Any
class A(val x: Any) : Parcelable
// CASE: list of Any
// REJECT: parcelize can't write a property of type Any
class A(val x: List<Any>) : Parcelable
// CASE: map of iterables
// REJECT: parcelize can't write a property of type Iterable<Int>
class A(val x: Map<String, Iterable<Int>>) : Parcelable
// CASE: data class of a library
// REJECT: parcelize can't write a property of type Pair<Int, Int>
class A(val x: List<@kotlinx.parcelize.DataClass Pair<Int, Int>>) : Parcelable
// CASE: type parameter
// REJECT: parcelize can't write a property of type Any
class A<T>(val x: T) : Parcelable
// CASE: list as a bound
// UNSUPPORTED: parcelize can't write a property of type L
class A<L : List<String>>(val x: L) : Parcelable
// CASE: raw map as a bound
// UNSUPPORTED: parcelize can't write a property of type L
class A<T, L : Map<String, T>>(val x: @kotlinx.parcelize.RawValue L) : Parcelable
// CASE: companion Parceler of another class
// UNSUPPORTED: a Parceler companion object of String, not A, is not supported
class A(val x: Int) : Parcelable {
    companion object : kotlinx.parcelize.Parceler<String> {
        override fun create(parcel: Parcel) = ""
        override fun String.write(parcel: Parcel, flags: Int) {}
    }
}
// CASE: Parceler of another type
// REJECT: parcelize can't write a property of type String
class A(val x: @kotlinx.parcelize.WriteWith<P> String) : Parcelable
// CASE: abstract Parceler
// REJECT: parcelize can't write a property of type Int
// REJECT: the Parceler of @kotlinx.parcelize.WriteWith must be an object
class A(val x: @kotlinx.parcelize.WriteWith<Q> Int) : Parcelable
// CASE: parameter that is no property
// REJECT: 'Parcelable' constructor parameter should be 'val' or 'var'
class A(val x: Int, y: Int) : Parcelable
// CASE: two Parcelers of one type
// REJECT: @TypeParceler for Int twice
@kotlinx.parcelize.TypeParceler<Int, P>() @kotlinx.parcelize.TypeParceler<Int, P>()
class A(val x: Int) : Parcelable
