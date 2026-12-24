import dev.zacsweers.metro.*
@MapKey
@Target(AnnotationTarget.CLASS)
annotation class Label(val value: String)
class Bad { @Label("bad") fun run() {} }
