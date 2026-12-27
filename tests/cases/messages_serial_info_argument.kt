// PLUGIN: serialization
// MESSAGES:
// The error is the argument's, not that a serializer can't have it.
import kotlinx.serialization.*

@OptIn(ExperimentalSerializationApi::class) @SerialInfo
annotation class Info(val n: Int)

@Serializable
class Main(@Info(if (true) 1 else 2) val a: Int)
