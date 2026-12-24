package fixtures
import dev.zacsweers.metro.*
@Inject class Engine { fun value() = 42 }
@HasMemberInjections abstract class Base {
    @Inject private lateinit var engine: Engine
    @Inject @Named("b") private lateinit var url: String
    @Inject protected lateinit var status: Engine
    fun ready() = ::status.isInitialized
    fun endpoint() = url
    fun run() = engine.value()
}
class Widget : Base()
