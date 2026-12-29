// Properties of one name that differ in their context parameters: each is found, not only the first.
// CASE: metadata
// A class that delegates them has a property for each in its metadata, and only the `var` is one.
// FILE: lib/l.kt
package l

interface Three {
    context(s: String) var x: Int
    val x: Int
    context(n: Int) val x: Int get() = n
    var String.e: Int
        get() = length
        set(value) {}
    val String.f: Int
}
class Impl : Three {
    context(s: String) override var x: Int
        get() = s.length
        set(value) {}
    override val x: Int get() = 7
    override val String.f: Int get() = 8
}
class OfLibrary(p: Three) : Three by p
// FILE: Main.kt
import l.*

interface Two {
    val y: Int
    context(s: String) var y: Int
}
class ByLibrary(p: Three) : Three by p
class ByProgram(p: Two) : Two by p

/// Reads the metadata, a protobuf message.
class Message(val bytes: ByteArray, var at: Int = 0, val end: Int = bytes.size) {
    fun number(): Int {
        var result = 0
        var shift = 0
        while (true) {
            val b = bytes[at++].toInt()
            result = result or ((b and 127) shl shift)
            if (b >= 0) return result
            shift += 7
        }
    }
    fun part(): Message {
        val size = number()
        at += size
        return Message(bytes, at - size, at)
    }
    fun forEach(visit: (field: Int, number: Int, part: Message?) -> Unit) {
        while (at < end) {
            val tag = number()
            if (tag and 7 == 2) visit(tag shr 3, 0, part()) else visit(tag shr 3, number(), null)
        }
    }
}

fun show(c: Class<*>) {
    val text = c.getAnnotation(Metadata::class.java)!!.data1.joinToString("").drop(1)
    val all = Message(ByteArray(text.length) { text[it].code.toByte() })
    all.part()
    var functions = 0
    val properties = mutableListOf<List<Int>>()
    all.forEach { field, _, part ->
        if (field == 9) functions++
        if (field == 10) {
            // The flags of the property, its getter and its setter.
            val flags = mutableListOf(-1, -1, -1)
            part!!.forEach { inner, n, _ -> if (inner == 11) flags[0] = n else if (inner == 7) flags[1] = n else if (inner == 8) flags[2] = n }
            properties += flags
        }
    }
    println("${c.simpleName}: $functions functions, properties ${properties.map { it.toString() }.sorted()}")
}

fun main() {
    show(OfLibrary::class.java)
    show(ByLibrary::class.java)
    show(ByProgram::class.java)
    println(ByLibrary(Impl()).x)
}
// CASE: accessors with bodies
// Of a delegated property, an accessor that has a body in the interface isn't a default one, so its setter has a parameter in the
// metadata. A setter is found by its property: `val isFoo` has none, and that of `u` has another name than `setU`.
// FILE: lib/l.kt
package l

interface Three {
    var x: Int
        get() = 1
        set(value) {}
    var u: UInt
    val isFoo: Int
    var foo: Int
}
// FILE: Main.kt
import l.*

interface Two {
    var x: Int
        get() = 1
        set(value) {}
    var u: UInt
    val isFoo: Int
    var foo: Int
}
class ByLibrary(p: Three) : Three by p
class ByProgram(p: Two) : Two by p

/// Reads the metadata, a protobuf message.
class Message(val bytes: ByteArray, var at: Int = 0, val end: Int = bytes.size) {
    fun number(): Int {
        var result = 0
        var shift = 0
        while (true) {
            val b = bytes[at++].toInt()
            result = result or ((b and 127) shl shift)
            if (b >= 0) return result
            shift += 7
        }
    }
    fun part(): Message {
        val size = number()
        at += size
        return Message(bytes, at - size, at)
    }
    fun forEach(visit: (field: Int, number: Int, part: Message?) -> Unit) {
        while (at < end) {
            val tag = number()
            if (tag and 7 == 2) visit(tag shr 3, 0, part()) else visit(tag shr 3, number(), null)
        }
    }
}

fun show(c: Class<*>) {
    val text = c.getAnnotation(Metadata::class.java)!!.data1.joinToString("").drop(1)
    val all = Message(ByteArray(text.length) { text[it].code.toByte() })
    all.part()
    val properties = mutableListOf<String>()
    all.forEach { field, _, part ->
        if (field == 10) {
            // The flags of the property, its getter and its setter, and whether it has the setter's parameter.
            var flags = ""
            part!!.forEach { inner, n, _ -> if (inner in 6..8 || inner == 11) flags += " $inner=$n" }
            properties += flags
        }
    }
    println("${c.simpleName}:${properties.sorted()}")
}

fun main() {
    show(ByLibrary::class.java)
    show(ByProgram::class.java)
}
// CASE: default accessors
// The class implements all of them, as the library's interface has no default methods.
// LIBRARY OPTIONS: -jvm-default=disable
// FILE: lib/l.kt
package l

interface Three {
    val x: Int get() = 7
    context(s: String) val x: Int get() = s.length
    context(n: Int) var x: Int
        get() = n
        set(value) { println("$n and $value") }
}
// FILE: Main.kt
import l.*

class Plain : Three
interface Below : Three
class Lower : Below

fun main() {
    for (value in listOf(Plain(), Lower())) {
        val int = Int::class.javaPrimitiveType
        println(Three::class.java.getMethod("getX").invoke(value))
        println(Three::class.java.getMethod("getX", String::class.java).invoke(value, "abc"))
        println(Three::class.java.getMethod("getX", int).invoke(value, 5))
        Three::class.java.getMethod("setX", int, int).invoke(value, 5, 6)
    }
}
// CASE: opt-in
// Each override needs what the property that it overrides asks for.
// NAMES:
// OTHER COLUMNS: Main.kt:14:30 Main.kt:19:33 Main.kt:22:30 Main.kt:27:33
// FILE: lib/l.kt
package l

@RequiresOptIn annotation class Marker

interface First {
    @Marker context(_: Int) val x: Int
    context(_: String) val x: Int
}
interface Second {
    context(_: Int) val x: Int
    @Marker context(_: String) val x: Int
}
// FILE: Main.kt
import l.*

interface OwnFirst {
    @Marker context(_: Int) val x: Int
    context(_: String) val x: Int
}
interface OwnSecond {
    context(_: Int) val x: Int
    @Marker context(_: String) val x: Int
}
class A : First {
    context(_: Int) override val x: Int get() = 1
    context(_: String) override val x: Int get() = 2
}
class B : Second {
    context(_: Int) override val x: Int get() = 1
    context(_: String) override val x: Int get() = 2
}
class C : OwnFirst {
    context(_: Int) override val x: Int get() = 1
    context(_: String) override val x: Int get() = 2
}
class D : OwnSecond {
    context(_: Int) override val x: Int get() = 1
    context(_: String) override val x: Int get() = 2
}
