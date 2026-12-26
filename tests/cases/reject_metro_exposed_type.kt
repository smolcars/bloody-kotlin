// PLUGIN: metro
// REJECT: 'public' function exposes its 'internal' return type 'Supervisor'
import dev.zacsweers.metro.*

abstract class AppScope private constructor()
internal interface Supervisor

@ContributesBinding(AppScope::class)
class Service @Inject constructor() : Supervisor {
    interface Nested { fun get(): Supervisor }
}

fun main() {}
