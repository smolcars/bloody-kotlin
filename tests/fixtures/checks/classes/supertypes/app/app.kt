// Each use as another class has a cast. With a version of the library that lacks the supertype, only the code that runs fails.
import lib.Adapter
import lib.Descriptor
import lib.Plain
import lib.Storage

class OldApi {
    val first: Descriptor = Plain

    fun register(storage: Storage) {
        storage.register(Adapter)
        storage.last = Plain
    }

    fun descriptor(): Descriptor = Adapter
}

fun main() {
    val failed = try {
        OldApi()
        false
    } catch (e: ClassCastException) {
        true
    }
    println(failed)
}
