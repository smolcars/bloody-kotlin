// NAMES:
// Nothing but the reference names the class, which has to be loaded to know that it takes a type argument.
fun Any?.name() = ""
fun <R> take(f: () -> R) = 1
fun <T, R> take(f: (T) -> R) = 2
val taken = take(java.lang.ref.WeakReference?::name)
