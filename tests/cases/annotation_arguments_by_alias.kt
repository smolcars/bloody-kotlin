// PLUGIN: serialization
// An imported entry counts, not the name that the import gives it, which can be another entry's.
import kotlin.DeprecationLevel.WARNING as HIDDEN
import kotlin.annotation.AnnotationRetention as SOURCE
import kotlin.annotation.AnnotationRetention.RUNTIME as BINARY
import kotlinx.serialization.*
import kotlinx.serialization.EncodeDefault.Mode.ALWAYS as NEVER
import kotlinx.serialization.json.*

@Retention(SOURCE.RUNTIME) annotation class Qualified
@Retention((BINARY)) annotation class Imported
@Qualified @Imported class Annotated

@Deprecated("old", level = (HIDDEN)) fun choose(x: String) = "string $x"
@Deprecated("old", level = HIDDEN) fun pick(x: String) = "string $x"
fun choose(x: Any) = "any $x"
fun pick(x: Any) = "any $x"

@OptIn(ExperimentalSerializationApi::class)
@Serializable
class Data(@EncodeDefault((NEVER)) val x: Int = 1, @EncodeDefault(NEVER) val y: Int = 2, val z: Int = 3)

fun main() {
    println(Annotated::class.java.annotations.map { it.annotationClass.java.name }.sorted())
    println(choose("a") + pick("b"))
    println(Json.encodeToString(Data()))
}
