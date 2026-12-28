// The receiver gives S an upper bound, which has to leave room for the T? below it.

class Id<T : Any>(val value: T)
open class Column<T>
class Param<T>(val value: T)
class Operation(val left: Any, val right: Any)

fun <T, S : T?> Column<in S>.wrap(value: T): Param<T> = Param(value)
fun <T> equal(column: Column<T>, value: T) = Operation(column, column.wrap(value))
fun <T : Comparable<T>> equal(column: Column<Id<T>>, value: T): Operation = Operation(column, column.wrap(value))

fun main() {
    println((equal(Column<Id<Int>>(), 1).right as Param<*>).value)
    println((equal(Column<String>(), "s").right as Param<*>).value)
}
