// PLUGIN: metro
import dev.zacsweers.metro.*
import l.*
import l.Color.GREEN
import l.Plugin.Companion.LAST

class P(val name: String) { override fun toString() = name }
abstract class S
@ContributesIntoMap(S::class) @PriorityKey(FIRST) @Inject class A : Plugin
@ContributesIntoMap(S::class) @PriorityKey(LAST) @Inject class B : Plugin
@ContributesIntoMap(S::class) @PriorityKey(C.OWN) @Inject class C : Plugin { companion object { const val OWN = -Plugin.LAST } }

@DependencyGraph(S::class) interface G {
    val plugins: Map<Int, Plugin>
    val strings: Map<String, P>
    val longs: Map<Long, P>
    val chars: Map<Char, P>
    val booleans: Map<Boolean, P>
    val bytes: Map<Byte, P>
    val floats: Map<Float, P>
    val colors: Map<Color, P>
    @Provides @IntoMap @StringKey("$NAME ${FIRST + 1}") fun string(): P = P("string")
    @Provides @IntoMap @LongKey(BIG) fun long(): P = P("long")
    @Provides @IntoMap @LongKey(5) fun small(): P = P("small")
    @Provides @IntoMap @CharKey(LETTER) fun char(): P = P("char")
    @Provides @IntoMap @BooleanKey(!YES) fun boolean(): P = P("boolean")
    @Provides @IntoMap @ByteKey(BYTE) fun byte(): P = P("byte")
    @Provides @IntoMap @FloatKey(HALF) fun float(): P = P("float")
    @Provides @IntoMap @ColorKey(GREEN) fun green(): P = P("green")
    @Provides @IntoMap @ColorKey(Color.RED) fun red(): P = P("red")

    @Tag(NAME, FIRST, [FIRST, 2]) val tagged: String
    @Provides @Tag("lib " + "name", 1_500, [1_500, 2]) fun tagged(): String = "same tag"
    @Provides @Tag(NAME, FIRST, [2]) fun other(): String = "other tag"
}

fun main() {
    val g = createGraph<G>()
    println(g.plugins.entries.sortedBy { it.key }.map { "${it.key}=${it.value::class.java.name}" })
    println("${g.strings} ${g.longs.toSortedMap()} ${g.chars} ${g.booleans} ${g.bytes} ${g.floats} ${g.colors.toSortedMap()}")
    println(g.tagged)
}
// FILE: lib/Lib.kt
package l
import dev.zacsweers.metro.*
interface Plugin { companion object { const val LAST = 9_000 } }
const val FIRST = 1_500
const val NAME = "lib name"
const val BIG = 5_000_000_000
const val LETTER = '\''
const val YES = true
const val BYTE: Byte = -7
const val HALF = .5f
enum class Color { RED, GREEN }
@MapKey annotation class PriorityKey(val priority: Int)
@MapKey annotation class LongKey(val key: Long)
@MapKey annotation class CharKey(val key: Char)
@MapKey annotation class BooleanKey(val key: Boolean)
@MapKey annotation class ByteKey(val key: Byte)
@MapKey annotation class FloatKey(val key: Float)
@MapKey annotation class ColorKey(val key: Color)
@Qualifier annotation class Tag(val name: String, val number: Int, val more: IntArray)
