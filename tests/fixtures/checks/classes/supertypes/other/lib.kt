// Another version of the library, in which Adapter's companion object and Plain aren't a Descriptor.
package lib

open class Descriptor

class Adapter {
    companion object
}

object Plain

class Storage {
    var last: Descriptor? = null

    fun register(descriptor: Descriptor) {
        last = descriptor
    }
}
