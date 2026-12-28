// An import can give Unit another name.
import kotlin.Unit as Done

var a = 1
    set(value): Done { field = value + 1 }

fun main() {
    a = 1
    println(a)
}
