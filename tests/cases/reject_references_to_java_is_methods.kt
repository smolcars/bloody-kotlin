// REJECT: The feature "references to synthetic java properties" is unsupported.
// There is no reference to the property isX that a method isX() of a Java class seems to be.
import java.io.File
import kotlin.reflect.*
val k: KProperty1<File, Boolean> = File::isHidden
val l: KCallable<Boolean> = File::isHidden
val m: (File) -> Boolean = File::isHidden
val n: KProperty<*> = File::isHidden
fun p(x: KProperty1<File, Boolean>) {}
fun q() { p(File::isHidden) }
