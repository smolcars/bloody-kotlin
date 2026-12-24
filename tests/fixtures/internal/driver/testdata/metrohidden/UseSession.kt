import feature.*
import dev.zacsweers.metro.*
@DependencyGraph(AppScope::class) interface Root
fun main() {
    val factory = createGraph<Root>() as Session.Builder
    val session = factory.make(5)
    check(session.api.size() == 5)
    check(extra(session) == 9)
}
