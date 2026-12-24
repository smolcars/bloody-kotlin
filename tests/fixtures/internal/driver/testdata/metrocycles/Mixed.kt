import dev.zacsweers.metro.*
@Inject class Eager(val lazy: Lazy<Both>, val eager: Both)
@Inject class Both(val eager: Eager)
@DependencyGraph interface Root { val eager: Eager } // ERROR found a dependency cycle
