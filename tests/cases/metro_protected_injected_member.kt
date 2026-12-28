// PLUGIN: metro
import dev.zacsweers.metro.*
@Inject class Status
@HasMemberInjections abstract class Screen {
    @Inject protected lateinit var status: Status
    fun ready() = ::status.isInitialized
}
class Page : Screen()
@DependencyGraph interface Graph { fun inject(screen: Screen) }
fun main() {
    val page = Page()
    check(!page.ready())
    createGraph<Graph>().inject(page)
    check(page.ready())
}
