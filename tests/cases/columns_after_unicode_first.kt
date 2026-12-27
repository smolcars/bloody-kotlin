// REJECT: 4:72: unresolved reference: bar
// Columns count UTF-16 units, also after comments, strings and names with other characters. The first parser reads this file.
fun main() {
    val `né` = 1
    /* é€😀 */ println("é😀" + `né`); println('é' + "${"😀".length}" + bar) // ü
}
