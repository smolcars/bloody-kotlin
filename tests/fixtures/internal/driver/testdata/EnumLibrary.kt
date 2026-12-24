package lib
import kotlinx.serialization.SerialName

enum class LibNamedPlain { A, @SerialName("external") B, C }
