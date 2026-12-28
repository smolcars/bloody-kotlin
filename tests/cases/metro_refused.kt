// PLUGIN: metro
import dev.zacsweers.metro.*

// CASE: missing binding
// REJECT: [Metro/MissingBinding]
class A
@DependencyGraph interface G { val a: A }
// CASE: cycle
// REJECT: [Metro/DependencyCycle]
@Inject class A(val b: B)
@Inject class B(val a: A)
@DependencyGraph interface G { val a: A }
// CASE: duplicate
// REJECT: [Metro/DuplicateBinding]
@DependencyGraph interface G { val s: String
@Provides fun a(): String = "a"
@Provides fun b(): String = "b" }
// CASE: provided and contributed
// REJECT: [Metro/DuplicateBinding]
interface S
@Inject @ContributesBinding(AppScope::class) class I : S
@DependencyGraph(AppScope::class) interface G { val s: S
@Provides fun s(): S = object : S {} }
// CASE: unscoped graph
// REJECT: [Metro/IncompatiblyScopedBindings]
@Inject @SingleIn(AppScope::class) class A
@DependencyGraph interface G { val a: A }
// CASE: extension with parameters
// REJECT: takes parameters
@GraphExtension interface E {
@GraphExtension.Factory interface F { fun create(@Provides s: String): E }
}
@DependencyGraph interface G { val e: E }
// CASE: guice interop
// OPTIONS: -P $METRO:enable-guice-runtime-interop=true
// UNSUPPORTED: enable-guice-runtime-interop
@DependencyGraph interface G
// CASE: generic graph
// UNSUPPORTED: Metro graphs with type parameters are not supported, as Metro 1.6.0 doesn't compile them
@DependencyGraph interface G<T> { val t: T
@DependencyGraph.Factory interface F<T> { fun create(@Provides t: T): G<T> } }
// CASE: generic contributed interface
// UNSUPPORTED: kc can't implement contributed interface C with type parameters, as Metro 1.6.0 doesn't compile them
@ContributesTo(AppScope::class) interface C<T>
@DependencyGraph(AppScope::class) interface G
// CASE: provides in a generic supertype
// REJECT: [Metro/MissingBinding]
interface M<T> { @Provides fun l(x: T): List<T> = listOf(x) }
@DependencyGraph interface G : M<String> { val l: List<String>
@Provides fun s(): String = "" }
// CASE: dynamic graph type of a parameter
// UNSUPPORTED: kc can't compile this call of createDynamicGraph
@DependencyGraph interface G
@BindingContainer object C
fun use(g: G) {}
fun g() = use(createDynamicGraph(C))
// CASE: dynamic graph of a non-container
// REJECT: 5:33: `createDynamicGraph` only accepts concrete, non-local binding container types as arguments. 'C' is not a binding container.
@DependencyGraph interface G
class C
fun g() = createDynamicGraph<G>(C())
// CASE: member of its own type
// UNSUPPORTED: [Metro/DependencyCycle]
@Inject class S { @Inject lateinit var s: S }
@DependencyGraph interface G { val s: S }
// CASE: provides in an abstract container
// REJECT: abstract binding containers cannot contain @Provides callables ('C' is an interface)
// OTHER LINES: ours reports the graph that uses the container
@BindingContainer interface C { @Provides fun s(): String = "" }
@DependencyGraph(bindingContainers = [C::class]) interface G { val s: String }
// CASE: callbacks of a graph that isn't closeable
// REJECT: 'G' has lifecycle callbacks, so it must implement CloseableGraph or SuspendCloseableGraph.
@OptIn(ExperimentalMetroApi::class) @DependencyGraph interface G { @OnGraphInit fun i() {} }
// CASE: callback that returns a value
// REJECT: lifecycle callbacks must return Unit.
@OptIn(ExperimentalMetroApi::class) @DependencyGraph interface G : CloseableGraph { @OnGraphInit fun i(): Int = 1 }
// CASE: ad-hoc extension factory
// REJECT: ad-hoc graph extension factories are not supported in Metro
@GraphExtension interface E { val s: String
@GraphExtension.Factory interface F { fun create(@Provides s: String): E } }
@DependencyGraph interface G { fun e(@Provides s: String): E }
// CASE: inject function with two parameters
// REJECT: inject functions must have exactly one parameter.
class T
@DependencyGraph interface G { fun inject(t: T, n: Int) }
// CASE: graph function with a parameter
// REJECT: inject functions must not return anything other than Unit.
class T
@DependencyGraph interface G { fun t(n: Int): T }
// CASE: open class with injected members
// REJECT: non-final class 'B' has declared member injections and must be annotated with @HasMemberInjections.
open class B { @Inject fun f(s: String) {} }
// CASE: interface with injected members
// REJECT: only regular classes can have member injections but containing class was INTERFACE.
interface I { @Inject fun f(s: String) {} }
// CASE: provides with type parameters
// REJECT: 6:16: type parameters on `@Provides` and `@Binds` functions need derived bindings, which are disabled.
class Box<T>(val v: T)
@DependencyGraph interface G { val b: Box<Int>
@Provides fun i(): Int = 1
@Provides fun <T> box(t: T): Box<T> = Box(t) }
// CASE: ambiguous derived binding
// OPTIONS: -P $METRO:enable-derived-bindings=true
// REJECT: [Metro/AmbiguousDerivedBinding] `Box<Int>` matches the generic providers `G.a` and `G.b`.
class Box<T>(val v: T)
@DependencyGraph interface G { val b: Box<Int>
@Provides fun i(): Int = 1
@Provides fun <T> a(t: T): Box<T> = Box(t)
@Provides fun <T> b(t: T): Box<T> = Box(t) }
// CASE: derived into set
// OPTIONS: -P $METRO:enable-derived-bindings=true
// REJECT: 6:11: `@Provides` functions with type parameters can't contribute to multibindings.
class Box<T>(val v: T)
@DependencyGraph interface G { val s: Set<Box<Int>>
@Provides fun i(): Int = 1
@Provides @IntoSet fun <T> box(t: T): Box<T> = Box(t) }
// CASE: derived into set, disabled
// REJECT: 6:25: type parameters on `@Provides` and `@Binds` functions need derived bindings, which are disabled.
class Box<T>(val v: T)
@DependencyGraph interface G { val s: Set<Box<Int>>
@Provides fun i(): Int = 1
@Provides @IntoSet fun <T> box(t: T): Box<T> = Box(t) }
// CASE: derived binds into map
// OPTIONS: -P $METRO:enable-derived-bindings=true
// REJECT: 6:8: `@Binds` functions with type parameters can't contribute to multibindings.
interface Base<T>
@Inject class Impl<T> : Base<T>
@DependencyGraph interface G { val m: Map<String, Base<Int>>
@Binds @IntoMap @StringKey("k") fun <T> b(x: Impl<T>): Base<T> }
// CASE: generic class into set
// OPTIONS: -P $METRO:enable-derived-bindings=true
// REJECT: 4:1: `@ContributesIntoSet` classes with type parameters can't contribute to multibindings.
interface Svc
@ContributesIntoSet(AppScope::class) @Inject class Impl<T> : Svc
@DependencyGraph(AppScope::class) interface G { val s: Set<Svc> }
// CASE: generic class into map
// REJECT: 4:1: `@ContributesIntoMap` classes with type parameters can't contribute to multibindings.
interface Svc
@ContributesIntoMap(AppScope::class) @StringKey("k") @Inject class Impl<T> : Svc
@DependencyGraph(AppScope::class) interface G { val s: Map<String, Svc> }
// CASE: generic class binding, disabled
// REJECT: 4:57: type parameters on `@ContributesBinding` classes need derived bindings, which are disabled.
interface Svc<T>
@ContributesBinding(AppScope::class) @Inject class Real<T> : Svc<T>
@DependencyGraph(AppScope::class) interface G { val s: Svc<Int> }
// CASE: unit accessor
// REJECT: graph accessor members must have a return type and cannot be Unit.
@DependencyGraph interface G { fun Int.f() }
// CASE: companions without companion blocks
// OPTIONS: -P $METRO:companion-mode=companion-block -P $METRO:generate-classes-in-ir=true
// REJECT: companion-mode=companion-block requires -Xcompanion-blocks or -Xcompanion-blocks-and-extensions.
@DependencyGraph interface G
// CASE: companions without classes in IR
// OPTIONS: -P $METRO:companion-mode=COMPATIBILITY -Xcompanion-blocks
// REJECT: companion-mode=compatibility requires generate-classes-in-ir=true.
@DependencyGraph interface G
// CASE: no such value
// OPTIONS: -P $METRO:generate-factories=yes
// REJECT: option generate-factories=yes is not true or false
@Inject class A
// CASE: map key on a function
// REJECT: not applicable to target
// OTHER LINES: JetBrains' also refuses the targets of the map key
@MapKey
@Target(AnnotationTarget.CLASS)
annotation class Label(val value: String)
class Bad { @Label("bad") fun run() {} }
