// PLUGIN: metro
// LIBRARY: metro
// A graph extension makes its parent's unscoped bindings itself, with its own
// sets, maps and bindings. The parent makes those scoped to it.
// FILE: lib/Lib.kt
package lib

import dev.zacsweers.metro.*

abstract class ActivityScope private constructor()

interface Plugin { val name: String }

@ContributesIntoSet(AppScope::class)
@ContributesIntoMap(AppScope::class)
@StringKey("app")
@Inject
class AppPlugin : Plugin { override val name get() = "app" }

@ContributesIntoSet(ActivityScope::class)
@ContributesIntoMap(ActivityScope::class)
@StringKey("activity")
@Inject
class ActivityPlugin : Plugin { override val name get() = "activity" }

fun Iterable<Plugin>.names() = map { it.name }.sorted().toString()

@Inject
class Members {
    @Inject lateinit var plugins: Set<Plugin>
}

@Inject
class Box<T>(val all: Set<T>)

@AssistedInject
class Page(@Assisted val number: Int, val plugins: Set<Plugin>) {
    @AssistedFactory
    interface Factory { fun open(number: Int): Page }
}

interface Holder { fun show(): List<String> }

@ContributesBinding(AppScope::class)
@Inject
class HolderImpl(
    private val set: Set<Plugin>,
    private val map: Map<String, Plugin>,
    private val providers: Map<String, Provider<Plugin>>,
    private val provider: Provider<Set<Plugin>>,
    private val lazy: Lazy<Set<Plugin>>,
    private val members: Members,
    private val box: Box<Plugin>,
    private val pages: Page.Factory,
) : Holder {
    override fun show() = listOf(
        set.names(), map.toSortedMap().keys.toString(), providers.values.map { it() }.names(),
        provider().names(), lazy.value.names(), members.plugins.names(), box.all.names(),
        pages.open(3).let { "${it.number} ${it.plugins.names()}" },
    )
}

interface ScopedHolder { val set: Set<Plugin> }

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class ScopedHolderImpl(override val set: Set<Plugin>) : ScopedHolder
// FILE: Main.kt
import dev.zacsweers.metro.*
import lib.*

abstract class DialogScope private constructor()

class Tab(val name: String)

// Only the extensions have a Tab and a State.
interface Step { val name: String }

@ContributesIntoSet(AppScope::class)
@Inject
class TabStep(private val tab: Tab) : Step { override val name get() = "tab " + tab.name }

@SingleIn(AppScope::class)
@ContributesIntoSet(AppScope::class)
@Inject
class SharedStep : Step { override val name = "shared" }

@SingleIn(ActivityScope::class)
@Inject
class State { var count = 0 }

interface Steps { val all: Set<Step>; val state: State }

@ContributesBinding(AppScope::class)
@Inject
class StepsImpl(override val all: Set<Step>, override val state: State) : Steps

class Summary(val text: String)

@SingleIn(AppScope::class)
@DependencyGraph(AppScope::class)
interface AppGraph {
    val holder: Holder
    val scoped: ScopedHolder
    val shared: SharedStep
    val summary: Summary

    @Multibinds(allowEmpty = true)
    val notes: Set<String>

    @Provides
    fun summary(plugins: Set<Plugin>, notes: Set<String>): Summary = Summary(plugins.names() + notes)
}

@SingleIn(ActivityScope::class)
@GraphExtension(ActivityScope::class)
interface ActivityGraph {
    val holder: Holder
    val scoped: ScopedHolder
    val steps: Steps
    val state: State
    val summary: Summary

    fun dialog(): DialogGraph

    @Provides fun tab(): Tab = Tab("activity")

    @Provides @IntoSet fun note(): String = "note"

    @ContributesTo(AppScope::class)
    @GraphExtension.Factory
    interface Factory { fun activity(): ActivityGraph }
}

@ContributesIntoSet(DialogScope::class)
@Inject
class DialogPlugin : Plugin { override val name get() = "dialog" }

@GraphExtension(DialogScope::class)
interface DialogGraph {
    val holder: Holder
    val steps: Steps
    val summary: Summary
}

fun main() {
    val app = createGraph<AppGraph>()
    val activity = app.activity()
    val dialog = activity.dialog()
    for (holder in listOf(app.holder, activity.holder, dialog.holder)) holder.show().forEach(::println)
    println(app.scoped === activity.scoped)
    println(activity.scoped.set.names())
    activity.state.count = 5
    for (steps in listOf(activity.steps, dialog.steps)) {
        println(steps.all.map { it.name }.sorted())
        println(steps.all.any { it === app.shared })
        println(steps.state.count)
    }
    for (summary in listOf(app.summary, activity.summary, dialog.summary)) println(summary.text)
}
