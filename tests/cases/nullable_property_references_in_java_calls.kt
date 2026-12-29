import java.util.*
import java.util.function.Function

class Entry(val published: Long?, val added: Int?, val name: String?) { fun title(): String? = name }
fun published(e: Entry): Long? = e.published
class Shelf<T>(val top: T?)

// Java's `map` takes null from a function, whatever the property's type is.
fun main() {
    val entries = listOf(Entry(3, 1, "b"), Entry(null, null, null))
    println(entries.stream().map(Entry::published).toList())
    println(entries.stream().map(Entry::added).toList())
    println(entries.stream().map(Entry::name).toList())
    println(entries.stream().map(Entry::title).toList())
    println(entries.stream().map(::published).count())
    println(Optional.of(entries[1]).map(Entry::published).isPresent)
    println(Optional.of(entries[0]).map(Entry::added).get() + 1)
    println(Optional.of(Shelf(1.5)).map(Shelf<Double>::top).get())
    val f: Function<Entry, Long?> = Function(Entry::published)
    println(f.apply(entries[1]))
    println(f.andThen { it ?: 0L }.apply(entries[1]))
}
