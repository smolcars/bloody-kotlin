object Library {
    private fun frame(name: String, size: Int) = name + size
    fun render(names: List<String>): List<String> {
        fun frame(name: String) = name.let { frame(it, it.length) }
        return names.map(::frame)
    }
}
fun main() { check(Library.render(listOf("x")) == listOf("x1")) }
