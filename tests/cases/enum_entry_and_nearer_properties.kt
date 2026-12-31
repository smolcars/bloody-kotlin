// CASE: in the enum and its companion
fun t(x: String) = "String"; fun t(x: Any) = "Any"
enum class E { A, B; companion object { private val B = "cb"; fun q() = B } }
enum class F { A, B;
    fun member() = "$B ${t(B)} ${Companion.B} ${run { B }} ${object { fun f() = B }.f()}"
    class Nested { fun f() = B }
    inner class Inner { fun f() = B }
    object Obj { fun f() = B }
    companion object {
        val B = "cb"
        val copy = B
        fun explicit() = "${F.B} ${t(F.B)} ${this.B}"
        fun other() = A
        fun local(): Int { val B = 1; return B }
        fun parameter(B: Int) = B
        fun lambda() = run { listOf(1).map { B }[0] }
        fun branch(x: F) = when (x) { F.A -> B; F.B -> "entry" }
        class In { fun f() = B }
    }
}
fun main() {
    val s: String = E.q(); println("$s ${s.length} ${t(E.q())}"); println(E.B)
    println(F.A.member()); println(F.Nested().f()); println(F.A.Inner().f()); println(F.Obj.f())
    println(F.copy); println(F.explicit()); println(F.other()); println(F.local()); println(F.parameter(3)); println(F.lambda()); println(F.branch(F.A)); println(F.Companion.In().f())
}
// CASE: in the classes and objects of an enum
fun t(x: String) = "String"; fun t(x: Any) = "Any"
val B = "top"
interface HasB { val B: String get() = "i" }
open class InCompanion { companion object { val B = "pc" } }
open class InPrivateCompanion { companion object { private val B = "pp" } }
open class Open { val B = "pi" }
open class Private { private val B = "pv" }
enum class E : HasB { A, B;
    fun f() = t(B); fun lambda() = run { t(B) }; fun obj() = object { fun f() = t(B) }.f()
    companion object { fun q() = t(B) }
}
enum class F { A, B;
    class N { val B = "n"; fun f() = t(B); fun obj() = object { fun f() = t(B) }.f(); inner class I { fun f() = t(B) } }
    class C { fun f() = t(B); companion object { val B = "nc"; fun f() = t(B) } }
    class OfCompanion : InCompanion() { fun f() = t(B) }
    class OfPrivateCompanion : InPrivateCompanion() { fun f() = t(B) }
    class OfOpen : Open() { fun f() = t(B); fun lambda() = run { t(B) } }
    class OfPrivate : Private() { fun f() = t(B) }
    object O { val B = "o"; fun f() = t(B); class X { fun f() = t(B) } }
    fun obj() = object { val B = "ob"; fun f() = t(B) }.f()
    fun local(): String { class L { val B = "l"; fun f() = t(B) }; return L().f() }
    fun receiver() = with(Open()) { t(B) + object { fun f() = t(B) }.f() }
    enum class G { B; fun f() = B.javaClass.name }
    enum class H { C; fun f() = t(B); companion object { val B = "hc" } }
}
enum class WithBody { A { val B = "body"; override fun f() = t(B) }, B { override fun f() = t(B) }; abstract fun f(): String }
class Out { companion object { val B = "out"; val C = "outc" }
    enum class E { A, B; fun f() = t(B) + t(C); companion object { fun q() = t(B) + t(C) } }
}
fun main() {
    println(E.A.f()); println(E.A.lambda()); println(E.A.obj()); println(E.q())
    println(F.N().f()); println(F.N().obj()); println(F.N().I().f()); println(F.C().f()); println(F.C.f()); println(F.OfCompanion().f()); println(F.OfPrivateCompanion().f())
    println(F.OfOpen().f()); println(F.OfOpen().lambda()); println(F.OfPrivate().f()); println(F.O.f()); println(F.O.X().f())
    println(F.A.obj()); println(F.A.local()); println(F.A.receiver()); println(F.G.B.f()); println(F.H.C.f())
    println(WithBody.A.f()); println(WithBody.B.f()); println(Out.E.A.f()); println(Out.E.q())
}
// CASE: written, called, referred to and in constants
annotation class Text(val s: String)
annotation class Entry(val e: E)
enum class E { A, B, isDaemon;
    class W { var B = "w"; fun write(): String { B = "z"; B += "1"; return B }; fun ref() = this::B.get() + ::B.name }
    class K { companion object { var B = "k"; fun write(): String { B = "z"; B += "1"; return B } }; fun write(): String { B = "y"; return B }; fun ref() = ::B.get() }
    class L { companion object { val B = { "called" }; fun call() = B() }; fun call() = B() }
    class T : Thread() { fun daemon() = isDaemon }
    class M { companion object { const val B = "b"; const val C = B + "c" }; @Text(B) fun text() {} }
    @Entry(B) fun entry() {}
}
fun annotations(c: Class<*>) = c.declaredMethods.flatMap { it.annotations.toList() }.toString()
fun main() {
    println(E.W().write()); println(E.W().ref()); println(E.K.write()); println(E.K().write()); println(E.K().ref()); println(E.L.call()); println(E.L().call()); println(E.T().daemon())
    println(E.M.C); println(annotations(E.M::class.java)); println(annotations(E::class.java))
}
// CASE: beside extension properties
fun t(x: String) = "String"; fun t(x: Any) = "Any"
val E.B get() = "extension"
val E.Companion.A get() = "extension"
enum class E { A, B; fun f() = t(B) + t(A); companion object { fun q() = t(B) + t(A) }; class N { fun f() = t(B) } }
fun main() { println(E.A.f()); println(E.q()); println(E.N().f()) }
// CASE: in the bodies of entries
fun t(x: String) = "String"; fun t(x: Any) = "Any"
enum class E {
    A { override fun f() = t(B); override fun obj() = object { fun f() = t(B) }.f(); override fun lambda() = listOf(1).map { t(B) }.toString() },
    B, C { val D = "own"; override fun f() = t(D) }, D;
    open fun f() = t(B); open fun obj() = ""; open fun lambda() = ""
    companion object { val B = "cb"; val D = "cd"; val F = "cf" }
}
fun main() { for (e in E.entries) println("${e.f()} ${e.obj()} ${e.lambda()}") }
// CASE: beside properties that don't apply
fun t(x: String) = "String"; fun t(x: Any) = "Any"
interface C; class C1 : C; class C2 : C
interface Box<T>
val <T : CharSequence> Box<T>.A get() = "extension"
context(c: C) val E.B: String get() = "extension"
enum class E : Box<Int> { A, B; fun f() = t(A) + t(B)
    class N {
        fun f() = t(B); context(c: C) fun one() = t(B); context(a: C1, b: C2) fun two() = t(B)
        companion object { context(c: C) val B: String get() = "n"; fun f() = t(B); context(c: C) fun one() = t(B); context(a: C1, b: C2) fun two() = t(B) }
    }
}
fun main() {
    println(E.A.f()); println(E.N().f()); println(E.N.f())
    context(C1()) { println(E.N().one()); println(E.N.one()); context(C2()) { println(E.N().two()); println(E.N.two()) } }
}
// CASE: beside extension properties whose type arguments don't fit
fun t(x: String) = "String"; fun t(x: Any) = "Any"
interface Duo<T, U>
val <T> Duo<T, Int>.A get() = "extension"
val <T> Duo<T, String>.B get() = "extension"
val <T> Duo<T, String>.C get() = E.A.c()
val E.Companion.C get() = E.A.c()
enum class E : Duo<String, Int> { A, B, C; fun f() = t(A) + t(B); fun c() = C
    class N : Duo<String, Int> { fun f() = t(B); companion object { val B = "n" } }
    class M : Duo<String, Int> { fun f() = t(B); companion object : Duo<String, Int> { fun f() = t(A) + t(B) } }
    class O : Duo<String, String> { fun f() = t(B); companion object { val B: Any = 1 } }
    companion object
}
fun main() { println(E.A.f()); println(E.A.c()); println(E.N().f()); println(E.M().f()); println(E.M.f()); println(E.O().f()) }
// CASE: beside properties with context parameters in several scopes
fun t(x: String) = "String"; fun t(x: Any) = "Any"
class C
open class Base<T> { context(c: T) val B: String get() = "inherited" }
enum class E { A, B;
    class N : Base<C>() { context(c: C) fun one() = t(B); fun none() = t(B) }
    class M { context(c: C) val B: Any get() = 1; context(c: C) fun one() = t(B); fun none() = t(B); companion object { val B = "m" } }
    class O { companion object { val B = "o" }; class P { companion object { context(c: C) val B: Any get() = 1 }; fun none() = t(B) } }
}
fun main() { context(C()) { println(E.N().one()); println(E.M().one()) }; println(E.N().none()); println(E.M().none()); println(E.O.P().none()) }
// CASE: a lambda with an entry captures no instance
import java.io.*
interface Marker
enum class E { A, B;
    open class N { fun maker(): () -> E { if (this is Marker) return (@JvmSerializableLambda { B }); return { B } } }
    class M : N(), Marker
}
fun main() { val f = E.M().maker(); ObjectOutputStream(ByteArrayOutputStream()).writeObject(f); println(f()) }
// CASE: beside a property at top level whose type comes from the read
val B = E.N().q()
enum class E { A, B; class N { companion object { val B = E.B }; fun q() = B } }
fun main() { println(B) }
// CASE: beside companion blocks and extensions
// OPTIONS: -Xcompanion-blocks-and-extensions
fun t(x: String) = "String"; fun t(x: Any) = "Any"
class Out { companion { val B = "out"; val C = "outc" }
    enum class E { A, B; fun f() = t(B) + t(C); class N { companion { val B = "n" }; fun f() = t(B) } }
}
class Z { enum class E { D; fun f() = t(D) } }
companion val Z.D = "extension"
fun main() { println(Out.E.A.f()); println(Out.E.N().f()); println(Z.E.D.f()) }
// CASE: beside companion blocks and extensions with context parameters
// OPTIONS: -Xcompanion-blocks-and-extensions
fun t(x: String) = "String"; fun t(x: Any) = "Any"
class C
enum class E { A, B, D;
    class N {
        companion { context(c: C) val B: String get() = "block" }
        fun none() = t(B) + t(D); context(c: C) fun one() = t(B) + t(D) + N.B + N.D
    }
}
context(c: C) companion val E.N.D: String get() = "extension"
fun main() { println(E.N().none()); context(C()) { println(E.N().one()) } }
// CASE: errors in what comes before an entry
// NAMES:
enum class E { A, B;
    class N { fun f(): Int = B; companion object { val B = missing(); fun g(): Int = B } }
    class R { fun f() = B; companion object { val B = g(); fun g() = B } }
    class V { fun f() { B = "" }; companion object { val B = "" } }
    class P : Base() { fun f(): Int = B }
    fun f(): String = B
    companion object { val B = 1; fun f(): String = B }
}
open class Base { companion object { private val B = "" } }
// CASE: a deprecated property before an entry
// NAMES:
enum class E { A, B;
    class D { fun f() = B; companion object { @Deprecated("") val B = "" } }
    fun f() = B
}
