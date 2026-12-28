// A class `kotlin` hides the package only for the names that it has.
package names

class kotlin { typealias Done = Unit }
var a = 0
    set(v): kotlin.Unit { field = v + 1 }
var b = 0
    set(v): kotlin.Done { field = v + 2 }
val c: kotlin.Int = 3

fun main() {
    a = 1
    b = 1
    println("$a $b $c")
}
