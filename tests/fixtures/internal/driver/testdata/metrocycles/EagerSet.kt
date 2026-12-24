import dev.zacsweers.metro.*
@Inject class A(val lazySet: Lazy<Set<B>>, val eagerSet: Set<B>)
@Inject class B(val a: A)
@DependencyGraph interface Root { // ERROR found a dependency cycle
    val a: A
    @Provides @IntoSet fun provideB(b: B): B = b
}
