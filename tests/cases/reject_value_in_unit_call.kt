// REJECT: inferred type is Int but Unit was expected
inline fun <R> show(f: () -> R): R = f()
fun take(f: () -> Unit) = f()

fun main(args: Array<String>) {
    take {
        // The R of show is a Unit here.
        show {
            if (args.isEmpty()) return@show 1
            2
        }
    }
}
