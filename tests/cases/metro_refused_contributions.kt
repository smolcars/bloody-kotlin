// PLUGIN: metro
// WITH: KC_METRO_INTEROP_CP KC_ANVIL_JAR
// Metro has a second error for the abstract class, the interface and the two constructors: its rule for injected
// classes, which ours doesn't have yet. It is on the line of the first one.
import dev.zacsweers.metro.*

interface Service
interface Of<T>

// CASE: no injection
// OPTIONS: -P $METRO:contributes-as-inject=false
// REJECT: `@ContributesIntoSet` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesIntoSet(AppScope::class)
class Log : Service
// CASE: abstract class
// REJECT: `@ContributesBinding` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesBinding(AppScope::class) abstract class Log : Service
// CASE: abstract class with type parameters
// OPTIONS: -P $METRO:enable-derived-bindings=true
// REJECT: `@ContributesBinding` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesBinding(AppScope::class) abstract class Log<T> : Of<T>
// CASE: interface
// REJECT: `@ContributesIntoMap` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesIntoMap(AppScope::class) @StringKey("log") interface Log : Service
// CASE: two constructors
// REJECT: `@ContributesIntoSet` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesIntoSet(AppScope::class) class Log @Inject constructor(val size: Int) : Service { @Inject constructor(text: String) : this(text.length) }
// CASE: two constructors, one assisted
// REJECT: `@ContributesBinding` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@ContributesBinding(AppScope::class) class Log @Inject constructor() : Service { @AssistedInject constructor(@Assisted size: Int) : this() }
// CASE: assisted constructor
// REJECT: `@ContributesBinding` is not applicable to `@AssistedInject`-annotated classes. Remove `@AssistedInject` or apply the contribution elsewhere.
@ContributesBinding(AppScope::class)
class Log @AssistedInject constructor(@Assisted val size: Int) : Service {
    @AssistedFactory
    fun interface Factory { fun create(size: Int): Log }
}
// CASE: assisted class, injected constructor
// REJECT: `@ContributesBinding` is not applicable to `@AssistedInject`-annotated classes. Remove `@AssistedInject` or apply the contribution elsewhere.
@AssistedInject @ContributesBinding(AppScope::class) class Log(@Assisted val size: Int) : Service { @Inject constructor() : this(1) }
// CASE: contribution of Anvil
// OPTIONS: -P $METRO:interop-include-anvil-annotations=true
// REJECT: `@ContributesIntoSet` is only applicable to constructor-injected classes, assisted factories, or objects. Ensure Log is injectable or a bindable object.
@com.squareup.anvil.annotations.ContributesMultibinding(AppScope::class)
class Log : Service
// CASE: binding of Anvil, assisted constructor
// OPTIONS: -P $METRO:interop-include-anvil-annotations=true
// REJECT: `@ContributesBinding` is not applicable to `@AssistedInject`-annotated classes. Remove `@AssistedInject` or apply the contribution elsewhere.
@com.squareup.anvil.annotations.ContributesBinding(AppScope::class)
class Log @AssistedInject constructor(@Assisted val size: Int) : Service
