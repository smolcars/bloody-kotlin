package library
sealed interface Data<out T> {
    class Waiting<out T>(val old: T? = null): Data<T>
    class Ready<out T>(val value: T): Data<T>
}
enum class Source { A, B }
enum class Dest { A, B; companion object }
