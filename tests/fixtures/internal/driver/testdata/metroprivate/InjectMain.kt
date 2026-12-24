import dev.zacsweers.metro.*
import fixtures.*
@DependencyGraph interface Root {
    fun inject(w: Widget)
    @Provides fun fallback(): String = "default"
    @Provides @Named("b") fun selected(): String = "selected"
}
fun main() {
    val w = Widget()
    check(!w.ready())
    createGraph<Root>().inject(w)
    check(w.ready())
    check(w.run() == 42)
    check(w.endpoint() == "selected") { w.endpoint() }
}
