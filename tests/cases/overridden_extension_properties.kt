// Overrides of extension properties that are members: those with other types in the superclass need bridges, also for setters.
interface Keyed<R, V> {
    val R.key: V
    var R.note: V
    val String.plain: Int get() = length
}
abstract class Base<R> : Keyed<R, String> {
    protected abstract val R.hidden: String
    override val R.key: String get() = "base " + hidden
    fun show(r: R) = r.hidden + "/" + r.key + "/" + r.note
}
class Entries : Base<Map.Entry<String, Int>>() {
    private val notes = mutableMapOf<String, String>()
    override val Map.Entry<String, Int>.hidden: String get() = "$key=$value"
    override var Map.Entry<String, Int>.note: String
        get() = notes[this.key] ?: "none"
        set(value) { notes[this.key] = value }
    override val String.plain: Int get() = -length
}
class Counts : Keyed<Int, Long> {
    override val Int.key: Long get() = this * 2L
    override var Int.note: Long
        get() = this + 1L
        set(value) { println("note of $this is $value") }
}
@JvmInline value class Meters(val n: Int)
@JvmInline value class Feet(val n: Int)
interface Lengths { val Meters.text: String; val Feet.text: String }
class Both : Lengths {
    override val Meters.text get() = "$n m"
    override val Feet.text get() = "$n ft"
}
class Named {
    inline val <reified T> T.kind: String get() = T::class.simpleName ?: "?"
    fun kinds() = 1.kind + "".kind
}
object Statics {
    @JvmStatic var StringBuilder.last: Char
        get() = this[length - 1]
        set(value) { setCharAt(length - 1, value) }
}
fun <R, V> read(k: Keyed<R, V>, r: R, v: V) = with(k) {
    r.note = v
    "${r.key} ${r.note} ${"abc".plain}"
}
fun main() {
    val entry = mapOf("a" to 1).entries.first()
    println(read(Entries(), entry, "written"))
    println(Entries().show(entry))
    println(read(Counts(), 5, 7L))
    with(Both()) { println(Meters(1).text + " " + Feet(2).text) }
    println(Named().kinds())
    val text = StringBuilder("abc")
    with(Statics) { text.last = 'x'; println("$text ${text.last}") }
    for (c in listOf(Entries::class, Counts::class, Both::class, Statics::class)) {
        for (m in c.java.declaredMethods.sortedBy { it.toString() }) println("$m bridge=${m.isBridge}")
    }
}
