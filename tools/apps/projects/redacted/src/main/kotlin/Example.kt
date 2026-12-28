package sample
@Retention(AnnotationRetention.SOURCE)
@Target(AnnotationTarget.PROPERTY)
annotation class Sensitive

data class Example(val id: Int, @Sensitive val note: String)
fun main() = println(Example(3, "test"))
