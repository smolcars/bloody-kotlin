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
