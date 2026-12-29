// The property is at top level or of a companion, so its reference has no receiver.
lateinit var top: String

val ready = ::top.isInitialized

fun chosen() = when (::top.isInitialized) {
    true -> 1
    false -> 2
}

fun assigned(): Int {
    val x: Int
    if (::top.isInitialized) x = 1 else x = 2
    return x
}

fun compared() = ::top.isInitialized == true
fun shown() = ::top.isInitialized.toString()
fun member(): Boolean {
    val made = object {
        val read = ::top.isInitialized
    }
    return made.read
}

inline fun later(): () -> Boolean = { ::top.isInitialized }

class InInitializer {
    val read: Boolean

    init {
        read = ::top.isInitialized
    }
}

class OfCompanion {
    companion object {
        lateinit var shared: String

        fun read() = ::shared.isInitialized
    }
}

fun main() {
    check(!ready && chosen() == 2 && assigned() == 2 && !compared() && shown() == "false")
    check(!member() && !later()() && !InInitializer().read && !OfCompanion.read())
    top = "a"
    OfCompanion.shared = "b"
    check(chosen() == 1 && assigned() == 1 && compared() && shown() == "true")
    check(member() && later()() && InInitializer().read && OfCompanion.read())
    println(::top.isInitialized)
}
