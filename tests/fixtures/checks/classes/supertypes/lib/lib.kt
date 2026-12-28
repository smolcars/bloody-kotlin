package lib

open class Descriptor

class Adapter {
    companion object : Descriptor()
}

object Plain : Descriptor()

class Storage {
    var last: Descriptor? = null

    fun register(descriptor: Descriptor) {
        last = descriptor
    }
}
