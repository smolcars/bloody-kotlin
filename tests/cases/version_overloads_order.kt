@file:OptIn(ExperimentalVersionOverloading::class)

// Each version's overload leaves out the parameters of the later ones. Versions are ordered as Maven's.
class Alpha(@IntroducedAt("1.0-alpha") first: Int = 1, @IntroducedAt("1-sp") second: Boolean = false)
class Underscore(@IntroducedAt("1") first: Int = 1, @IntroducedAt("1.a") second: Boolean = false, @IntroducedAt("1_m") third: Long = 1)
class Same(@IntroducedAt("1.0-rc-1") first: Int = 1, @IntroducedAt("1-CR1") second: Boolean = false, @IntroducedAt("1.0") third: Long = 1)
class Cycle(@IntroducedAt("1") first: Int = 1, @IntroducedAt("1-sp") second: Boolean = false, @IntroducedAt("1.0.rc1") third: Long = 1)
class Large(@IntroducedAt("9223372036854775807") first: Int = 1, @IntroducedAt("9223372036854775808") second: Boolean = false)

fun main() {
    for (c in listOf(Alpha::class, Underscore::class, Same::class, Cycle::class, Large::class)) {
        println(c.java.name + c.java.declaredConstructors.map { it.parameterTypes.map { it.simpleName }.toString() + it.isSynthetic }.sorted())
    }
}
