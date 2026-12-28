class Watch(private val text: CharSequence): CharSequence by text {
    override fun get(index: Int): Char = text[text.length - 1 - index]
    override fun subSequence(startIndex: Int, endIndex: Int): CharSequence = Watch(text.subSequence(startIndex, endIndex))
}
fun main() {
    val value: CharSequence = Watch("ab")
    check(value.length == 2)
    check(value[0] == 'b' && value[1] == 'a')
}
