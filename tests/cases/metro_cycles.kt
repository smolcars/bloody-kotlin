// PLUGIN: metro
// CASE: lazy
import dev.zacsweers.metro.*
@SingleIn(AppScope::class) @Inject class A(val b: Lazy<B>)
@Inject class B(val a: A)
@DependencyGraph(AppScope::class) interface Root { val a: A }
fun main() {
    val a = createGraph<Root>().a
    check(a.b.value.a === a)
}
// CASE: lazy set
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
// CASE: lazy and eager
// REJECT: found a dependency cycle
import dev.zacsweers.metro.*
@Inject class Eager(val lazy: Lazy<Both>, val eager: Both)
@Inject class Both(val eager: Eager)
@DependencyGraph interface Root { val eager: Eager }
// CASE: lazy and eager set
// REJECT: found a dependency cycle
import dev.zacsweers.metro.*
@Inject class A(val lazySet: Lazy<Set<B>>, val eagerSet: Set<B>)
@Inject class B(val a: A)
@DependencyGraph interface Root {
    val a: A
    @Provides @IntoSet fun provideB(b: B): B = b
}
