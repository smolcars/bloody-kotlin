import dev.zacsweers.metro.*
@SingleIn(AppScope::class) @Inject class A(val b: Lazy<B>)
@Inject class B(val a: A)
@DependencyGraph(AppScope::class) interface Root { val a: A }
fun main() {
    val a = createGraph<Root>().a
    check(a.b.value.a === a)
}
