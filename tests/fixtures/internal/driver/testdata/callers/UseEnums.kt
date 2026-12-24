import library.Source
import library.Source.A
import library.Source.B
import library.Dest

fun Dest.Companion.convert(value: Source) = when (value) {
    A -> Dest.B
    B -> Dest.A
}
fun main() {
    check(Dest.convert(Source.A) == Dest.B)
    check(Dest.convert(Source.B) == Dest.A)
}
