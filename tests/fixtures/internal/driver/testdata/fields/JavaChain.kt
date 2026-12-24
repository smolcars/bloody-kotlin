class Layout {
    private val binding = Binding.inflate()
    fun test() = binding.first != null && binding.second != null && binding.first.length > binding.second.length
}
fun main() { check(Layout().test()) }
