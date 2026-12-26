// REJECT: protected function call from public-API inline function is prohibited: 'plus'
open class Sum {
    protected operator fun plus(other: Int) = "sum $other"

    inline fun add() = this + 1
}

fun main() {
    println(Sum().add())
}
