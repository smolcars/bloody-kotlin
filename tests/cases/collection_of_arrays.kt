// The bridges of a collection whose elements are arrays check their class, `[Ljava/lang/String;`.
class Rows(private val rows: List<Array<String>>) : AbstractList<Array<String>>() {
    override val size get() = rows.size
    override fun get(index: Int) = rows[index]
}

class Delegating(rows: List<Array<String>>) : List<Array<String>> by rows

class Numbers(rows: List<IntArray>) : Collection<IntArray> by rows

fun main() {
    val row = arrayOf("a")
    for (rows in listOf<List<Any>>(Rows(listOf(row)), Delegating(listOf(row)))) {
        println("${rows.contains(row)} ${rows.contains("a")} ${rows.indexOf(row)} ${rows.lastIndexOf(1)}")
    }
    val numbers = intArrayOf(1)
    val all: Collection<Any> = Numbers(listOf(numbers))
    println("${all.contains(numbers)} ${all.contains(row)}")
}
