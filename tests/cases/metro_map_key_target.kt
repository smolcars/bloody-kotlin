// PLUGIN: metro
// LIBRARY PLUGIN:
// FILE: lib/MapLib.kt
import dev.zacsweers.metro.*

@MapKey
@Target(AnnotationTarget.CLASS, AnnotationTarget.PROPERTY)
@Retention(AnnotationRetention.RUNTIME)
annotation class Label(val value: String)
// FILE: Main.kt
import dev.zacsweers.metro.*
interface Service
abstract class Scope
@Inject
@Label("ok")
@ContributesIntoMap(Scope::class)
class Impl : Service
fun main() {
    val binding = Impl::class.java.declaredClasses.flatMap { it.declaredMethods.toList() }
        .single { it.getAnnotation(Label::class.java) != null }
    check(binding.getAnnotation(Label::class.java).value == "ok")
}
