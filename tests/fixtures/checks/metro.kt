// kc: -metro -jvm-target 17
import dev.zacsweers.metro.*

// REFUSED missing binding
// ERROR [Metro/MissingBinding]
class A
@DependencyGraph interface G { val a: A }
// REFUSED cycle
// ERROR [Metro/DependencyCycle]
@Inject class A(val b: B)
@Inject class B(val a: A)
@DependencyGraph interface G { val a: A }
// REFUSED duplicate
// ERROR [Metro/DuplicateBinding]
@DependencyGraph interface G { val s: String
@Provides fun a(): String = "a"
@Provides fun b(): String = "b" }
// REFUSED provided and contributed
// ERROR [Metro/DuplicateBinding]
interface S
@Inject @ContributesBinding(AppScope::class) class I : S
@DependencyGraph(AppScope::class) interface G { val s: S
@Provides fun s(): S = object : S {} }
// REFUSED unscoped graph
// ERROR [Metro/IncompatiblyScopedBindings]
@Inject @SingleIn(AppScope::class) class A
@DependencyGraph interface G { val a: A }
// REFUSED extension with parameters
// ERROR takes parameters
@GraphExtension interface E {
@GraphExtension.Factory interface F { fun create(@Provides s: String): E }
}
@DependencyGraph interface G { val e: E }
// UNSUPPORTED guice interop
// OPTIONS -P $METRO:enable-guice-runtime-interop=true
// ERROR enable-guice-runtime-interop
@DependencyGraph interface G
// UNSUPPORTED generic graph
@DependencyGraph interface G<T> { val t: T
@DependencyGraph.Factory interface F<T> { fun create(@Provides t: T): G<T> } }
// UNSUPPORTED generic contributed interface
@ContributesTo(AppScope::class) interface C<T>
@DependencyGraph(AppScope::class) interface G
// REFUSED provides in a generic supertype
// ERROR [Metro/MissingBinding]
interface M<T> { @Provides fun l(x: T): List<T> = listOf(x) }
@DependencyGraph interface G : M<String> { val l: List<String>
@Provides fun s(): String = "" }
// UNSUPPORTED dynamic graph type of a parameter
@DependencyGraph interface G
@BindingContainer object C
fun use(g: G) {}
fun g() = use(createDynamicGraph(C))
// REFUSED dynamic graph of a non-container
// ERROR 5:33: `createDynamicGraph` only accepts concrete, non-local binding container types as arguments. 'C' is not a binding container.
@DependencyGraph interface G
class C
fun g() = createDynamicGraph<G>(C())
// REFUSED member of its own type
// ERROR [Metro/DependencyCycle]
@Inject class S { @Inject lateinit var s: S }
@DependencyGraph interface G { val s: S }
// REFUSED provides in an abstract container
// ERROR abstract binding containers cannot contain @Provides callables ('C' is an interface)
@BindingContainer interface C { @Provides fun s(): String = "" }
@DependencyGraph(bindingContainers = [C::class]) interface G { val s: String }
// REFUSED callbacks of a graph that isn't closeable
// ERROR 'G' has lifecycle callbacks, so it must implement CloseableGraph or SuspendCloseableGraph.
@OptIn(ExperimentalMetroApi::class) @DependencyGraph interface G { @OnGraphInit fun i() {} }
// REFUSED callback that returns a value
// ERROR lifecycle callbacks must return Unit.
@OptIn(ExperimentalMetroApi::class) @DependencyGraph interface G : CloseableGraph { @OnGraphInit fun i(): Int = 1 }
// REFUSED ad-hoc extension factory
// ERROR ad-hoc graph extension factories are not supported in Metro
@GraphExtension interface E { val s: String
@GraphExtension.Factory interface F { fun create(@Provides s: String): E } }
@DependencyGraph interface G { fun e(@Provides s: String): E }
// REFUSED inject function with two parameters
// ERROR inject functions must have exactly one parameter.
class T
@DependencyGraph interface G { fun inject(t: T, n: Int) }
// REFUSED graph function with a parameter
// ERROR inject functions must not return anything other than Unit.
class T
@DependencyGraph interface G { fun t(n: Int): T }
// REFUSED open class with injected members
// ERROR non-final class 'B' has declared member injections and must be annotated with @HasMemberInjections.
open class B { @Inject fun f(s: String) {} }
// REFUSED interface with injected members
// ERROR only regular classes can have member injections but containing class was INTERFACE.
interface I { @Inject fun f(s: String) {} }
// REFUSED provides with type parameters
// ERROR 6:16: type parameters on `@Provides` and `@Binds` functions need derived bindings, which are disabled.
class Box<T>(val v: T)
@DependencyGraph interface G { val b: Box<Int>
@Provides fun i(): Int = 1
@Provides fun <T> box(t: T): Box<T> = Box(t) }
// REFUSED ambiguous derived binding
// OPTIONS -P $METRO:enable-derived-bindings=true
// ERROR [Metro/AmbiguousDerivedBinding] `Box<Int>` matches the generic providers `G.a` and `G.b`.
class Box<T>(val v: T)
@DependencyGraph interface G { val b: Box<Int>
@Provides fun i(): Int = 1
@Provides fun <T> a(t: T): Box<T> = Box(t)
@Provides fun <T> b(t: T): Box<T> = Box(t) }
// REFUSED derived into set
// OPTIONS -P $METRO:enable-derived-bindings=true
// ERROR 6:11: `@Provides` functions with type parameters can't contribute to multibindings.
class Box<T>(val v: T)
@DependencyGraph interface G { val s: Set<Box<Int>>
@Provides fun i(): Int = 1
@Provides @IntoSet fun <T> box(t: T): Box<T> = Box(t) }
// REFUSED derived into set, disabled
// ERROR 6:25: type parameters on `@Provides` and `@Binds` functions need derived bindings, which are disabled.
class Box<T>(val v: T)
@DependencyGraph interface G { val s: Set<Box<Int>>
@Provides fun i(): Int = 1
@Provides @IntoSet fun <T> box(t: T): Box<T> = Box(t) }
// REFUSED derived binds into map
// OPTIONS -P $METRO:enable-derived-bindings=true
// ERROR 6:8: `@Binds` functions with type parameters can't contribute to multibindings.
interface Base<T>
@Inject class Impl<T> : Base<T>
@DependencyGraph interface G { val m: Map<String, Base<Int>>
@Binds @IntoMap @StringKey("k") fun <T> b(x: Impl<T>): Base<T> }
// REFUSED generic class into set
// OPTIONS -P $METRO:enable-derived-bindings=true
// ERROR 4:1: `@ContributesIntoSet` classes with type parameters can't contribute to multibindings.
interface Svc
@ContributesIntoSet(AppScope::class) @Inject class Impl<T> : Svc
@DependencyGraph(AppScope::class) interface G { val s: Set<Svc> }
// REFUSED generic class into map
// ERROR 4:1: `@ContributesIntoMap` classes with type parameters can't contribute to multibindings.
interface Svc
@ContributesIntoMap(AppScope::class) @StringKey("k") @Inject class Impl<T> : Svc
@DependencyGraph(AppScope::class) interface G { val s: Map<String, Svc> }
// REFUSED generic class binding, disabled
// ERROR 4:57: type parameters on `@ContributesBinding` classes need derived bindings, which are disabled.
interface Svc<T>
@ContributesBinding(AppScope::class) @Inject class Real<T> : Svc<T>
@DependencyGraph(AppScope::class) interface G { val s: Svc<Int> }
// REFUSED unit accessor
// ERROR graph accessor members must have a return type and cannot be Unit.
@DependencyGraph interface G { fun Int.f() }
// REFUSED companions without companion blocks
// OPTIONS -P $METRO:companion-mode=companion-block -P $METRO:generate-classes-in-ir=true
// ERROR companion-mode=companion-block requires -Xcompanion-blocks or -Xcompanion-blocks-and-extensions.
@DependencyGraph interface G
// REFUSED companions without classes in IR
// OPTIONS -P $METRO:companion-mode=COMPATIBILITY -Xcompanion-blocks
// ERROR companion-mode=compatibility requires generate-classes-in-ir=true.
@DependencyGraph interface G
// REFUSED no such value
// OPTIONS -P $METRO:generate-factories=yes
// ERROR option generate-factories=yes is not true or false
@Inject class A
