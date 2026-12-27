// MESSAGES: -Xreturn-value-checker=full
// Which warnings @OptIn and @Suppress stop, in every form that kotlinc takes their arguments in.
import kotlin.RequiresOptIn.Level.WARNING as ERROR

@RequiresOptIn(level = (RequiresOptIn.Level.WARNING)) annotation class Ask
@RequiresOptIn("care" + "ful", RequiresOptIn.Level.WARNING) annotation class Care
@RequiresOptIn(level = (ERROR)) annotation class Alias
@Ask fun ask() {}
@Alias fun alias() {}
fun renamed() { alias() }
@Care fun care() {}
fun neither() { ask() }
@OptIn(Care::class) fun other() { ask(); care() }
@OptIn(*[Ask::class, Care::class]) fun spread() { ask(); care() }
@OptIn(markerClass = [Ask::class, Care::class]) fun named() { ask(); care() }
@OptIn((Ask::class), (Care::class)) fun parentheses() { ask(); care() }

const val NAME = "RETURN_VALUE_NOT_USED"
fun value() = 1
@Suppress("RETURN_VALUE_NOT_USED") fun literal() { value() }
@Suppress("RETURN_VALUE_" + "NOT_USED") fun joined() { value() }
@Suppress(NAME) fun constant() { value() }
@Suppress(names = ["OTHER", ("RETURN_VALUE_NOT_USED")]) fun array() { value() }
@Suppress("OTHER") fun none() { value() }
@Suppress("RETURN_VALUE_NOT_USED" + 1) fun part() { value() }
@Suppress("RETURN_VALUE_" + ("NOT_USED") + 1) fun parts() { value() }
