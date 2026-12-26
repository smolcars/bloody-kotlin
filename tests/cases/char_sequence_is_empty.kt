// JDK 15's CharSequence.isEmpty() is hidden in Kotlin, with its overrides:
// isEmpty() is the standard library's extension, unless called on super.
interface HasEmpty { fun isEmpty(): Boolean }

class Text(val s: String) : HasEmpty, CharSequence by s {
    override fun isEmpty(): Boolean { println("Text"); return true }
    fun own() = isEmpty()
    fun above() = super<CharSequence>.isEmpty()
}

class Plain(val s: String) : CharSequence by s { fun isEmpty() = "Plain" }
class Default(val s: String) : CharSequence by s { fun isEmpty(x: Int = 0) = "Default" }
class Numbers : ArrayList<Int>() { override fun isEmpty(): Boolean { println("Numbers"); return super.isEmpty() } }

fun <T : CharSequence> generic(t: T) = t.isEmpty()

fun main() {
    val text = Text("a")
    println(text.isEmpty().toString() + " " + text.own() + " " + text.above() + " " + (text as HasEmpty).isEmpty())
    println(generic(text).toString() + " " + text.run { isEmpty() } + " " + text.let(Text::isEmpty) + " " + (text::isEmpty)())
    println(Plain("a").isEmpty().toString() + " " + Default("a").isEmpty() + " " + Numbers().isEmpty())
    println(StringBuilder().isEmpty().toString() + " " + java.nio.CharBuffer.wrap("a").isEmpty() + " " + StringBuffer().let(StringBuffer::isEmpty))
}
