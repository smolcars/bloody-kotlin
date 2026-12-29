// CASE: inside the call of a member
// Only the bound of `byFileName` says what T is until the call around gives a type.
interface Entry { val fileName: String; val fileLength: Long }
class Cloud(override val fileName: String, override val fileLength: Long, val changed: Long) : Entry
fun <T : Entry> byFileName(): Comparator<T> = Comparator { a, b -> a.fileName.compareTo(b.fileName) }
fun <T> comparator(byName: Comparator<T>, size: (T) -> Long, date: (T) -> Long): Comparator<T> =
    Comparator<T> { a, b -> size(a).compareTo(size(b)) }.thenComparing { a, b -> date(a).compareTo(date(b)) }.then(byName)
fun sort(files: List<Cloud>): List<Cloud> {
    val comparator = compareByDescending<Cloud> { it.changed > 5 }
        .then(comparator(byFileName(), { it.fileLength }, { it.changed }))
    return files.sortedWith(comparator)
}
fun main() { println(sort(listOf(Cloud("b", 2, 1), Cloud("a", 2, 1), Cloud("c", 1, 9), Cloud("d", 2, 0))).map { it.fileName }) }
// CASE: with the type of another argument
interface Entry { val fileName: String; val fileLength: Long }
class Cloud(override val fileName: String, override val fileLength: Long, val changed: Long) : Entry
fun <T : Entry> byFileName(): Comparator<T> = Comparator { a, b -> a.fileName.compareTo(b.fileName) }
fun <T> comparator(byName: Comparator<T>, size: (T) -> Long): Comparator<T> = Comparator<T> { a, b -> size(a).compareTo(size(b)) }.then(byName)
fun <T> both(x: T, c: Comparator<in T>) = c.compare(x, x)
fun main() { println(both(Cloud("a", 1, 2), comparator(byFileName(), { it.changed }))) }
// CASE: with a lambda outside the parentheses
interface Entry { val fileName: String; val fileLength: Long }
class Cloud(override val fileName: String, override val fileLength: Long, val changed: Long) : Entry
fun <T : Entry> byFileName(): Comparator<T> = Comparator { a, b -> a.fileName.compareTo(b.fileName) }
fun <T> comparator(byName: Comparator<T>, size: (T) -> Long): Comparator<T> = Comparator<T> { a, b -> size(a).compareTo(size(b)) }.then(byName)
fun <T> both(x: T, c: Comparator<in T>) = c.compare(x, x)
fun main() { println(both(Cloud("a", 1, 2), comparator(byFileName()) { it.changed })) }
