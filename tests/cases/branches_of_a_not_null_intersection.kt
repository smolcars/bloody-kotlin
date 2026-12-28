// Both parts of an R & I? are not null after the check, so that the branches are too.
interface Named { fun name() = "named" }
class Dog : Named

inline fun <reified R> test(x: Named?, first: Boolean): String {
    if (x is R) {
        if (x != null) {
            val y = if (first) x else x
            return y.name()
        }
    }
    return "none"
}

fun main() {
    println(test<Dog>(Dog(), true))
    println(test<Dog>(null, true))
    println(test<Dog?>(null, false))
}
