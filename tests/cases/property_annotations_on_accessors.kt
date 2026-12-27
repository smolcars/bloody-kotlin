import java.io.IOException
import java.lang.reflect.Modifier

@Target(AnnotationTarget.PROPERTY_GETTER)
annotation class Plain

open class Members @Throws(IllegalStateException::class) constructor() {
    @Throws(java.io.IOException::class) constructor(n: Int) : this()
    @get:Synchronized val defaultGetter: String? = null
    @set:Synchronized var defaultSetter: String? = null
    @get:Synchronized @set:Synchronized var both: Int = 0
    @get:Synchronized val written: String get() = "body"
    @get:Synchronized @get:Plain var writtenSetter: Int = 0
        @Synchronized set(value) { field = value + 1 }
    @get:Strictfp val strict: Double = 1.0
    @get:Throws(IllegalStateException::class) val throwingGetter: String? = null
    @set:Throws(IllegalStateException::class, java.io.IOException::class) var throwingSetter: String? = null
    @get:Throws(IllegalStateException::class) val writtenThrows: String get() = "body"
    var throwsOnAccessor: Int
        @Throws(IllegalStateException::class) get() = 1
        @Throws(java.io.IOException::class) set(value) {}
    @field:JvmSynthetic val syntheticField: String? = null
    @JvmSynthetic val syntheticByDefault: String? = null
    @JvmField @field:JvmSynthetic var exposedField: Int = 0
    @field:JvmSynthetic lateinit var late: String
    @JvmSynthetic @JvmField val exposedByDefault: Int = 0
    @get:Synchronized open val overridable: Int = 0
    @get:JvmName("renamed") @get:Synchronized val named: Int = 0
    companion object {
        @JvmStatic @get:Synchronized @get:Throws(IllegalStateException::class) val shared: Int = 0
        @JvmStatic @get:Synchronized val sharedWritten: Int get() = 1
        @field:JvmSynthetic val syntheticShared: String = "a".repeat(2)
        @JvmStatic @Synchronized fun function() {}
    }
}

interface Contract {
    @get:Throws(IllegalStateException::class) val abstractThrows: Int
}

interface Hidden {
    @get:JvmSynthetic @set:JvmSynthetic var hidden: Int
    @get:JvmSynthetic val withBody: Int get() = 1
}
interface WithDefault {
    @get:Throws(IllegalStateException::class) val withDefault: Int get() = 1
}

class ByParameter(
    @get:Synchronized val a: Int,
    @field:JvmSynthetic @set:Throws(IllegalStateException::class) var b: Int,
)

class ByDelegate {
    @get:Synchronized @get:Throws(IllegalStateException::class) val lazily: Int by lazy { 1 }
}

@JvmInline value class Value @Throws(IllegalStateException::class) constructor(val x: Int) : Contract {
    @Throws(IOException::class) constructor(a: String, b: Int = 1) : this(a.length + b)
    @get:Throws(IOException::class) override val abstractThrows: Int get() = 1
    @get:Throws(IOException::class) @get:Strictfp val y: Int get() = 1
    @Throws(IOException::class) @Strictfp fun function(a: Int = 1) = a
    @JvmSynthetic fun hidden() = 1
}

class ByValue @Throws(IllegalStateException::class) constructor(v: Value, n: Int = 1) {
    @Throws(IOException::class) constructor(v: Value, s: String) : this(v, s.length)
}

@get:Synchronized val topLevel: Int = 0
@get:Synchronized val topLevelWritten: Int get() = 1
@field:JvmSynthetic @get:Throws(IllegalStateException::class) var topLevelField: String = "x"

fun describe(c: Class<*>) {
    println(c.name)
    for (m in c.declaredMethods.filter { "\$lambda" !in it.name }.sortedBy { it.name + it.parameterTypes.toList() })
        println("  ${m.name} ${Modifier.toString(m.modifiers)} synthetic=${m.isSynthetic} throws=${m.exceptionTypes.map { it.name }}")
    for (k in c.declaredConstructors.sortedBy { it.parameterTypes.toList().toString() })
        println("  new${k.parameterTypes.map { it.name }} throws=${k.exceptionTypes.map { it.name }}")
    for (f in c.declaredFields.sortedBy { it.name })
        println("  ${f.name} ${Modifier.toString(f.modifiers)} synthetic=${f.isSynthetic}")
}

fun main() {
    describe(Members::class.java)
    describe(Members.Companion::class.java)
    describe(Contract::class.java)
    describe(Hidden::class.java)
    describe(WithDefault::class.java)
    describe(ByParameter::class.java)
    describe(ByDelegate::class.java)
    describe(Value::class.java)
    describe(ByValue::class.java)
    describe(Class.forName("MainKt"))
    val members = Members()
    println(Thread.holdsLock(members))
    members.both = 3
    println(members.both)
}
