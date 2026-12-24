import dev.zacsweers.metro.*
@SingleIn(AppScope::class) @Inject class A(val lazySet: Lazy<Set<B>>)
@Inject class B(val a: A)
@DependencyGraph(AppScope::class) interface Root {
    val a: A
    @Provides @IntoSet fun provideB(b: B): B = b
}
fun main() {
    val a = createGraph<Root>().a
    check(a.lazySet.value.single().a === a)
}
