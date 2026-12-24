class Impl : Matrix() {
    override fun select(entries: Array<String?>) { entries[0] = "ok" }
    override fun load(parts: Array<out Array<out IntArray>>): Int = super.load(parts)
    fun verify() {
        val data = arrayOfNulls<String>(1)
        select(data)
        check(data.first() == "ok")
        check(load(arrayOf(arrayOf(intArrayOf(7)))) == 7)
    }
}
fun main() = Impl().verify()
