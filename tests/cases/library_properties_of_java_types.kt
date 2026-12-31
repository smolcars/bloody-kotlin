// A Kotlin property of a library whose type comes from Java's `Integer` is an `Int!`: it takes null and may hold it.
// CASE: member
fun main() {
    val library = lib.Library()
    println("${library.x}")
    library.x = null
    println("${library.x}")
    println(library.x == null)
    println(library.x ?: "none")
    val kept: Int? = library.x
    println(kept)
    try {
        val n: Int = library.x
        println(n)
    } catch (e: NullPointerException) { println("null") }
    library.x = 7
    val n: Int = library.x
    println(n + library.x)
    library.x++
    library.x += 2
    println(++library.x)
    println(library.x--)
    val none: Int? = null
    library.x = none
    println("${library.x}")
    lib.Library().x = null
}
// FILE: lib/Library.kt
package lib
class Library { var x = java.lang.Integer.getInteger("missing", 5) }

// CASE: top level
import lib.top

fun main() {
    println("${top}")
    top = null
    println("${top}")
    println(top == null)
    println(top ?: "none")
    val kept: Int? = top
    println(kept)
    try {
        val n: Int = top
        println(n)
    } catch (e: NullPointerException) { println("null") }
    top = 7
    val n: Int = top
    println(n + top)
    top++
    top += 2
    println(++top)
    println(top--)
    lib.top = null
    println("${lib.top}")
}
// FILE: lib/Library.kt
package lib
var top = java.lang.Integer.getInteger("missing", 5)

// CASE: other primitives, statics and custom accessors
import lib.*

fun main() {
    val library = Library()
    library.long = null
    library.boolean = null
    library.double = null
    library.char = null
    println("${library.long} ${library.boolean} ${library.double} ${library.char}")
    library.long = 3L
    library.boolean = true
    library.double = 1.5
    library.char = 'c'
    println("${library.long + 1} ${!library.boolean} ${library.double * 2} ${library.char + 1}")
    if (library.boolean) println("yes")
    Holder.x = null
    println("${Holder.x}")
    Holder.field = null
    println("${Holder.field}")
    WithCompanion.x = null
    println("${WithCompanion.x}")
    library.custom = null
    library.custom = 4
}
// FILE: lib/Library.kt
package lib
class Library {
    var long = java.lang.Long.getLong("missing", 5L)
    var boolean = java.lang.Boolean.valueOf("true")
    var double = java.lang.Double.valueOf("2.5")
    var char = java.lang.Character.valueOf('a')
    private var kept: Int? = 0
    var custom
        get() = java.lang.Integer.getInteger("missing", 5)
        set(value) { println("custom $value"); kept = value }
}
object Holder {
    var x = java.lang.Integer.getInteger("missing", 5)
    @JvmField var field = java.lang.Integer.getInteger("missing", 5)
}
class WithCompanion { companion object { var x = java.lang.Integer.getInteger("missing", 5) } }

// CASE: extensions
import lib.*

fun main() {
    val library = Library()
    library.number = null
    val none: Int? = null
    library.number = none
    library.number = 5
    library.number += 2
    println(++library.number)
    val old = library.number--
    println(old)
    library.text = null
    copied = null
    println(++copied)
    with(library) {
        library.member = null
        println(++library.member)
        val v = library.member++
        println(v)
    }
}
// FILE: lib/Library.kt
package lib
class Library {
    var Library.member
        get() = java.lang.Integer.getInteger("missing", 5)
        set(value) { println("member $value") }
}
var Library.number
    get() = java.lang.Integer.getInteger("missing", 5)
    set(value) { println("number $value") }
var Library.text
    get() = java.lang.System.getProperty("missing", "a")
    set(value) { println("text $value") }
inline var copied
    get() = java.lang.Integer.getInteger("missing", 5)
    set(value) { println("copied $value") }

// CASE: extensions of the same module
class Own
var Own.number
    get() = java.lang.Integer.getInteger("missing", 5)
    set(value) { println("number $value") }
var Own.text
    get() = java.lang.System.getProperty("missing", "a")
    set(value) { println("text $value") }

fun main() {
    Own().number = null
    println(++Own().number)
    val old = Own().number++
    println(old)
    Own().text = null
}

// CASE: static accessors
import lib.*

fun main() {
    println(++Holder.x)
    val old = Holder.x++
    println(old)
    Holder.x += 3
    println(Holder.x)
    Holder.x = null
    println("${Holder.x}")
    WithCompanion.x = null
    println("${WithCompanion.x}")
}
// FILE: lib/Library.kt
package lib
object Holder { @JvmStatic var x = java.lang.Integer.getInteger("missing", 5) }
class WithCompanion { companion object { @JvmStatic var x = java.lang.Integer.getInteger("missing", 5) } }

// CASE: functions, values and type arguments
import lib.*

fun main() {
    val number: Int? = none()
    println(number)
    println(none() ?: "none")
    println("${none()} ${value} ${none() == null}")
    println(some() + 1)
    println(list[0] + 1)
    println(array[0] + 1)
    array[0] = null
    println("${array[0]}")
    val (first, second) = pair
    println(first + second.length)
    val reference = Library::x
    val library = Library()
    reference.set(library, null)
    println("${reference.get(library)}")
}
// FILE: lib/Library.kt
package lib
fun none() = java.lang.Integer.getInteger("missing")
fun some() = java.lang.Integer.getInteger("missing", 5)
val value = java.lang.Integer.getInteger("missing")
val list = listOf(java.lang.Integer.getInteger("missing", 5))
val array = arrayOf(java.lang.Integer.getInteger("missing", 5))
val pair = Pair(java.lang.Integer.getInteger("missing", 5), "abc")
class Library { var x = java.lang.Integer.getInteger("missing", 5) }

// CASE: inherited from an open class
open class Child : lib.Parent() {
    fun run() {
        super.x = null
        println("${super.x}")
        this.x = null
        println("${this.x}")
        x = 1
        val v = ++super.x
        val w = super.x++
        println("$v $w $x")
    }
}
class Over : lib.Parent() { override var x: Int = 9 }
class OverNullable : lib.Parent() { override var x: Int? = null }

fun main() {
    Child().run()
    val over: lib.Parent = Over()
    println(over.x)
    over.x = 3
    println(over.x + 1)
    val nullable: lib.Parent = OverNullable()
    println("${nullable.x}")
    nullable.x = 4
    println("${nullable.x}")
    nullable.x = null
    println("${nullable.x}")
}
// FILE: lib/Library.kt
package lib
open class Parent { open var x = java.lang.Integer.getInteger("missing", 5) }

// CASE: String and the same module
import lib.*

class Own { var x = java.lang.Integer.getInteger("missing", 5) }
var own = java.lang.Integer.getInteger("missing", 5)

fun main() {
    val library = Library()
    library.text = null
    println("${library.text}")
    text = null
    println("${text}")
    val mine = Own()
    mine.x = null
    println("${mine.x}")
    own = null
    println("${own}")
    library.plain = 6
    library.nullable = null
    println("${library.plain} ${library.nullable}")
}
// FILE: lib/Library.kt
package lib
class Library {
    var text = java.lang.System.getProperty("missing", "a")
    var plain: Int = 5
    var nullable: Int? = 5
}
var text = java.lang.System.getProperty("missing", "a")
