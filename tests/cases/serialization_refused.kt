// PLUGIN: serialization
import kotlinx.serialization.*

// CASE: SERIALIZER_NOT_FOUND Any
// REJECT: Main.kt:4:16: serializer was not found for type 'Any'
@Serializable
class A(val x: Any)
// CASE: SERIALIZER_NOT_FOUND Date
// REJECT: Main.kt:4:16: serializer was not found for type 'Date?'
@Serializable
class A(val x: java.util.Date?)
// CASE: SERIALIZER_NOT_FOUND Date list
// REJECT: Main.kt:4:33: serializer was not found for type 'Date'
@Serializable
class A(val x: Map<String, List<java.util.Date>>)
// CASE: SERIALIZER_NOT_FOUND generic
// REJECT: Main.kt:4:16: serializer was not found for type 'Optional<Date>'
@Serializable
class A(val x: java.util.Optional<java.util.Date>)
// CASE: SERIALIZER_NOT_FOUND iface arg
// REJECT: Main.kt:4:49: serializer was not found for type 'Any'
@Serializable
class A(val x: (Any) -> Unit, val y: Comparable<Any>)
// CASE: SERIALIZER_NOT_FOUND iface Date
// REJECT: Main.kt:4:49: serializer was not found for type 'Date'
@Serializable
class A(val x: java.util.function.Supplier<List<java.util.Date>>?)
// CASE: SERIALIZER_NOT_FOUND class
// REJECT: Main.kt:5:33: serializer was not found for type 'B'
abstract class B
@Serializable
class A(val x: Int, val y: List<B>)
// CASE: SERIALIZER_NOT_FOUND star
// REJECT: Main.kt:4:34: serializer was not found for type 'Any?'
// REJECT: Main.kt:4:62: serializer was not found for type 'Any?'
@Serializable
class A(val x: Int, val y: Array<*>, val z: Map<String, List<*>?>)
// CASE: SERIALIZABLE_ANNOTATION_IGNORED
// REJECT: Main.kt:3:1: the @Serializable annotation without arguments can be used only on sealed interfaces
@Serializable
interface A
// CASE: ANONYMOUS_OBJECTS_NOT_SUPPORTED
// REJECT: Main.kt:3:28: anonymous objects and classes contained in them are not serializable
val o = object { fun f() { @Serializable class C(val a: Int) } }
// CASE: ANONYMOUS_OBJECTS_NOT_SUPPORTED meta
// REJECT: Main.kt:4:28: anonymous objects and classes contained in them are not serializable
@OptIn(ExperimentalSerializationApi::class) @MetaSerializable annotation class M
val o = object { fun f() { @M class C(val a: Int) } }
// CASE: COMPANION_OBJECT_IS_SERIALIZABLE_INSIDE_SERIALIZABLE_CLASS
// REJECT: Main.kt:5:1: this class is a companion object for a @Serializable class A.
@Serializable
class A(val x: Int) {
@Serializable companion object
}
// CASE: COMPANION_OBJECT_IS_SERIALIZABLE_INSIDE_SERIALIZABLE_CLASS meta
// REJECT: Main.kt:6:1: this class is a companion object for a @Serializable class A.
@OptIn(ExperimentalSerializationApi::class) @MetaSerializable annotation class M
@M
class A(val x: Int) {
@Serializable companion object
}
// CASE: META_SERIALIZABLE_NOT_APPLICABLE
// REJECT: Main.kt:4:45: @MetaSerializable annotation can be used only on top-level annotation classes.
class O {
@OptIn(ExperimentalSerializationApi::class) @MetaSerializable annotation class M
}
// CASE: INNER_CLASSES_NOT_SUPPORTED
// REJECT: Main.kt:4:1: inner serializable classes (with a reference to outer this) are not supported.
class O {
@Serializable inner class I(val x: Int)
}
// CASE: INNER_CLASSES_NOT_SUPPORTED meta
// REJECT: Main.kt:5:1: inner serializable classes
@OptIn(ExperimentalSerializationApi::class) @MetaSerializable annotation class M
class O {
@M inner class I(val x: Int)
}
// CASE: INNER_CLASSES_NOT_SUPPORTED local
// REJECT: Main.kt:3:21: inner serializable classes
fun f() { class L { @Serializable inner class I(val x: Int) } }
// CASE: CUSTOM_SERIALIZER_PARAM_ILLEGAL_COUNT
// REJECT: Main.kt:8:23: custom serializer 'StrMapSer<*>' cannot be used for 'Map<String, V (of class StrMapSer<V>)>' since it has an invalid number of parameters in the primary constructor: expected no parameters or 2, but has 1 parameters
class StrMapSer<V>(v: KSerializer<V>) : KSerializer<Map<String, V>> {
override val descriptor: kotlinx.serialization.descriptors.SerialDescriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: Map<String, V>) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): Map<String, V> = TODO()
}
@Serializable class A(@Serializable(with = StrMapSer::class) val m: Map<String, Int>)
// CASE: CUSTOM_SERIALIZER_PARAM_ILLEGAL_TYPE
// REJECT: Main.kt:8:23: custom serializer 'StrangeSer<*>' cannot be used for 'List<T (of class StrangeSer<T>)>'. The type of parameter 'v' in the serializer's primary constructor must be 'KSerializer'.
class StrangeSer<T>(v: String) : KSerializer<List<T>> {
override val descriptor: kotlinx.serialization.descriptors.SerialDescriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: List<T>) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): List<T> = TODO()
}
@Serializable class A(@Serializable(with = StrangeSer::class) val m: List<Int>)
// CASE: SERIALIZER_NOT_FOUND generic serializer
// REJECT: Main.kt:8:71: serializer was not found for type 'Any?'
class BoxSer<T>(t: KSerializer<T>) : KSerializer<List<T>> {
override val descriptor: kotlinx.serialization.descriptors.SerialDescriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: List<T>) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): List<T> = TODO()
}
@Serializable class A(@Serializable(with = BoxSer::class) val m: List<*>)
// CASE: local capture
// UNSUPPORTED: local @Serializable classes that capture values are not supported, nor does kotlinc compile them
@Serializable
class A(val x: Int)
fun f(n: Int) {
@Serializable class L(val y: Int = n)
}
// CASE: local capture for a later call
// UNSUPPORTED: local @Serializable classes that capture values are not supported, nor does kotlinc compile them
fun f(k: Int): Any? {
var w = "w"
fun h(k: Int): Any? {
@Serializable class L(val n: Int) { fun p() = if (n > 0) h(n - 1) else null }
val r = L(k).p()
w += "x"
return r
}
return h(k)
}
// CASE: local this for a later call
// UNSUPPORTED: local @Serializable classes that capture values are not supported, nor does kotlinc compile them
class A(val q: Int) {
fun f(k: Int): Any? {
fun h(k: Int): Any? {
@Serializable class L(val n: Int) { fun p() = if (n > 0) h(n - 1) else null }
val r = L(k).p()
return listOf(r, q)
}
return h(k)
}
}
// CASE: local generic
// UNSUPPORTED: local @Serializable classes in generic code are not supported, nor does kotlinc compile them
@Serializable
class A(val x: Int)
fun <T> f() {
@Serializable class L(val y: Int)
}
// CASE: KEEP_SERIALIZER_ANNOTATION_USELESS
// REJECT: only allowed on classes marked with @Serializable(CustomSerializer::class)
object S : KSerializer<A> {
override val descriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: A) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): A = TODO()
}
@Serializable
@KeepGeneratedSerializer
class A(val x: Int)
// CASE: KEEP_SERIALIZER_ANNOTATION_USELESS no
// REJECT: only allowed on classes marked with @Serializable(CustomSerializer::class)
object S : KSerializer<A> {
override val descriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: A) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): A = TODO()
}
@KeepGeneratedSerializer
class A(val x: Int)
// CASE: KEEP_SERIALIZER_ANNOTATION_USELESS local
// REJECT: only allowed on classes marked with @Serializable(CustomSerializer::class)
object S : KSerializer<A> {
override val descriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: A) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): A = TODO()
}
class A(val x: Int)
fun f() {
@Serializable
@KeepGeneratedSerializer
class L(val x: Int)
}
// CASE: KEEP_SERIALIZER_ANNOTATION_ON_POLYMORPHIC
// REJECT: not applicable for abstract or sealed classes and interfaces
object S : KSerializer<A> {
override val descriptor get() = TODO()
override fun serialize(encoder: kotlinx.serialization.encoding.Encoder, value: A) {}
override fun deserialize(decoder: kotlinx.serialization.encoding.Decoder): A = TODO()
}
@Serializable(with = S::class)
@KeepGeneratedSerializer
abstract class A(val x: Int)
