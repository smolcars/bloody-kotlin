import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
class A(val x: Int) : Parcelable

@Parcelize
class B<T : Parcelable>(var x: T) : Parcelable

@Parcelize
object C : Parcelable
