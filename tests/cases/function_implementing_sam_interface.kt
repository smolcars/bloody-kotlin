// An object implementing both a function type and a Java SAM interface calls Kotlin's function overload over Java's SAM overload.
import java.util.function.Consumer

class G : (Int) -> Unit, Consumer<Int> {
    override fun invoke(p1: Int) { println("invoke:$p1") }
    override fun accept(t: Int) { println("accept:$t") }
}

fun main() {
    listOf(1, 2).forEach(G())
}
