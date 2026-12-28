// REJECT: is lower than
@file:OptIn(ExperimentalVersionOverloading::class)
// The compiler marks types in its messages with these characters.
class PairProbe(
    @IntroducedAt("2.0") first: Int = 1,
    @IntroducedAt("1.0\u0000`\n") second: Boolean = false
)
class OtherProbe(
    @IntroducedAt("2.0") first: Int = 1,
    @IntroducedAt("1.0\u0000`\n0\u0000`\n") second: Boolean = false
)
fun main() = println(PairProbe())
