// CASE: sort keys that can be null
// NAMES:
// ONLY JETBRAINS: Main.kt:9:40: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:9:40: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:9:57: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:10:40: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:10:40: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:10:57: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:11:27: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:11:37: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:11:51: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:12:36: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:12:46: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:12:60: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:21: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:13:31: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:14:31: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:14:34: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:14:36: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:60: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:15:77: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:16:57: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:16:67: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:16:69: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:18:42: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:18:47: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:26:33: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:26:33: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:26:50: INAPPLICABLE_CANDIDATE
// ONLY JETBRAINS: Main.kt:27:41: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:27:51: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:27:65: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:45: CANNOT_INFER_PARAMETER_TYPE
// ONLY JETBRAINS: Main.kt:28:49: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:9:40: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:10:40: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:11:27: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:12:36: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:13:21: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:14:31: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:15:60: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:16:57: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:18:42: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:26:33: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:27:41: UPPER_BOUND_VIOLATED
// ONLY OURS: Main.kt:28:45: UPPER_BOUND_VIOLATED
import java.util.*

class Entry(val added: Long?, val name: String) {
    fun size(): Long? = added
}

fun <K : Comparable<K>> by(f: (Entry) -> K) {}

fun referenceToProperty() = Comparator.comparing(Entry::added)
fun referenceToFunction() = Comparator.comparing(Entry::size)
fun lambda() = Comparator.comparing { e: Entry -> e.added }
fun lambdaThatCalls() = Comparator.comparing { e: Entry -> e.size() }
fun ownFunction() = by(Entry::added)
fun ownFunctionWithLambda() = by { it.added }
fun expectedForReference(): Comparator<Entry> = Comparator.comparing(Entry::added)
fun expectedForLambda(): Comparator<Entry> = Comparator.comparing { it.added }
fun writtenArguments(): Comparator<Entry> = Comparator.comparing<Entry, Long> { it.added }
fun sorted(x: List<Long?>) = Collections.sort(x)
fun checked(e: Entry) = Comparator.comparing<Entry, Long> { it.added!! }.compare(e, e)
fun names(): Comparator<Entry> = Comparator.comparing(Entry::name)
fun lengths(): Comparator<Entry> = Comparator.comparing { it.name.length }
fun rest(): Comparator<Entry> = Comparator.comparing { e: Entry -> e.name }.thenComparing { e: Entry -> e.added ?: 0L }

enum class Color { Red }
class Paint(val color: Color?)
fun nullableEnum() = Comparator.comparing(Paint::color)
fun nullableEnumInLambda() = Comparator.comparing { p: Paint -> p.color }
fun greatest(x: List<Color?>) = Collections.max(x)
fun colors(): Comparator<Paint> = Comparator.comparing { it.color!! }
open class Base<T>(val id: T)
class User : Base<Long>(1L)
fun wrongType(x: List<User>): List<String> = x.map(User::id)
