// REJECT: is lower than
@file:OptIn(ExperimentalVersionOverloading::class)
// 1.0-alpha comes before 1, and so before 1-sp.
class PairProbe(
    @IntroducedAt("1-sp") first: Int = 1,
    @IntroducedAt("1.0-alpha") second: Boolean = false
)
fun main() = println(PairProbe())
