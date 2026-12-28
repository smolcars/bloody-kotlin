// PLUGIN: serialization
// MESSAGES: -Wextra
// The plugin adds a constructor with parameters of the same names, which aren't judged again.
import kotlinx.serialization.Serializable

@Serializable class Odd(val `a?`: Int, val b: String)
