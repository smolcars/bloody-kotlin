// @JvmSynthetic is Kotlin's by what it names, not by its spelling.
import kotlin.jvm.JvmSynthetic as Hide
@Target(AnnotationTarget.PROPERTY_GETTER) annotation class JvmSynthetic
class Host {
    companion object {
        @JvmStatic @get:JvmSynthetic val visible = 1
        @JvmStatic @get:Hide val hidden = 2
    }
}
fun main() {
    for (c in listOf(Host::class.java, Host.Companion::class.java))
        for (m in c.declaredMethods.filter { it.name == "getVisible" || it.name == "getHidden" }.sortedBy { it.name })
            println("${c.name} ${m.name} ${m.isSynthetic} ${m.annotations.toList()}")
}
