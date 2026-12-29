// CASE: outside of objects and of overrides
// REJECT: only members in named objects and companion objects can be annotated with '@JvmStatic'
// REJECT: override member cannot be '@JvmStatic' in an object
interface T { val String.o: Int; var String.p: Int }
class A {
    val String.x: Int @JvmStatic get() = 1
    @get:JvmStatic val String.y: Int get() = 1
    var String.z: Int
        get() = 1
        @JvmStatic set(v) {}
    @JvmStatic val String.w: Int get() = 1
}
object O : T {
    override val String.o: Int @JvmStatic get() = 1
    override var String.p: Int
        get() = 1
        @JvmStatic set(v) {}
}
class C { companion object : T {
    override val String.o: Int @JvmStatic get() = 1
    override var String.p: Int
        @JvmStatic get() = 1
        @JvmStatic set(v) {}
} }
fun main() { val o = object { val String.x: Int @JvmStatic get() = 1 } }
