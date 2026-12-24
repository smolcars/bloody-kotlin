package lib
interface Creator {
    fun create(first: String = "O", second: String = "K", flag: Boolean = false): String
}
class Impl : Creator {
    override fun create(first: String, second: String, flag: Boolean) = first + second
}
object Factory : Creator by Impl()
