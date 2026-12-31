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
// CASE: after smart casts of this and as targets
fun t(x: String) = "String"; fun t(x: Any) = "Any"
interface Duo<T, U>
var <T> Duo<T, String>.B: String get() = "unfit"; set(v) { println("unfit setter $v") }
var <T> Duo<T, Int>.D: String get() = "extension"; set(v) { println("setter $v") }
enum class E { A, B, D;
    open class N { fun f() = if (this is M) t(B) + t(D) + "$B$D" else ""; fun set() { if (this is M) { D = "1"; D += "2" } } }
    class M : N(), Duo<String, Int>
    open class O { fun set() { if (this is P) { B = "3"; B += "4"; println(B) } }; companion object { var B = "o" } }
    class P : O(), Duo<String, Int>
    class Q : Duo<String, Int> { fun set() { B = "5"; B += "6"; println(B); D = "7"; with("") { B = "8" }; println(B) }; companion object { var B = "q"; var D = "q" } }
}
fun main() { println(E.M().f()); E.M().set(); E.P().set(); E.Q().set() }
// CASE: beside inherited extension properties with context parameters
class C; class R
open class Base<T> { context(c: T) val R.B: String get() = "inherited" }
enum class E { A, B; class N : Base<C>() { context(c: C) fun one() = with(R()) { B }; fun none() = with(R()) { B } } }
fun main() { context(C()) { println(E.N().one()) }; println(E.N().none()) }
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
// CASE: companion blocks and extensions with context parameters as targets
// OPTIONS: -Xcompanion-blocks-and-extensions
class C(var n: Int)
enum class E { A, B, D;
    class N {
        companion { context(c: C) var B: Int get() = c.n; set(value) { c.n = value } }
        context(c: C) fun block(): Int { B += 3; B = B * 2; N.B += 1; B++; return B }
        context(c: C) fun extension(): Int { D += 3; D = D * 2; N.D += 1; D++; return D }
    }
}
context(c: C) companion var E.N.D: Int get() = c.n; set(value) { c.n = value }
fun main() { context(C(2)) { println(E.N().block()); println(E.N().extension()) } }
// CASE: a companion extension beside a companion block's property without context arguments
// OPTIONS: -Xcompanion-blocks-and-extensions
class C
enum class E { A, B; class N { companion { context(c: C) val B: String get() = "block" }; fun none() = B; context(c: C) fun one() = B } }
class M { companion { context(c: C) val B: String get() = "block" }; fun none() = B; context(c: C) fun one() = B }
@get:JvmName("ofN") companion val E.N.B: String get() = "extension"
@get:JvmName("ofM") companion val M.B: String get() = "extension"
fun main() { println(E.N().none()); println(M().none()); context(C()) { println(E.N().one()); println(M().one()) } }
// CASE: several properties of one name in companion blocks and extensions
// OPTIONS: -Xcompanion-blocks-and-extensions
class X(var n: Int); class Y(var n: Int); fun t(x: String) = "String"; fun t(x: Any) = "Any"
enum class E { A, B, D;
    class N {
        companion { context(x: X) var B: Any get() = x.n; set(v) { x.n = 5 }; context(y: Y) var B: String get() = "y" + y.n; set(v) { y.n = 7 } }
        fun none() = B; context(x: X) fun one() = t(B); context(y: Y) fun two() = t(B) + N.B
        context(y: Y) fun set() { B = "z"; println(B); B += "q"; println(D); D = "r" }
    }
    class M { companion { context(x: X) val B: String get() = "x"; val B: String get() = "plain" }; fun f() = B }
}
class O { companion { context(x: X) val B: String get() = "x"; val B: String get() = "plain" }; fun f() = B }
companion val E.N.B: String get() = "extension"
@get:JvmName("ofO") companion val O.B: String get() = "extension"
context(x: X) companion val E.N.D: Any get() = "dx"
context(y: Y) companion var E.N.D: String get() = "dy"; set(v) { println("D $v") }
fun main() {
    println(E.N().none()); context(X(1)) { println(E.N().one()) }; context(Y(1)) { println(E.N().two()); E.N().set() }
    println(E.M().f()); println(O().f())
}
// CASE: extension properties with ambiguous context arguments
interface C; class X : C; class Y : C
context(c: C) var E.N.B: String get() = "extension"; set(v) { println("setter $v") }
enum class E { A, B; class N { companion object { var B = "n" }; context(x: X, y: Y) fun f() { println(B); B = "after"; println(B) } } }
fun main() { context(X(), Y()) { E.N().f() } }
// CASE: an extension property whose receiver decides its context argument
interface Box<T>
class C<T>(val v: T)
context(c: C<T>) val <T> Box<T>.B: String get() = "extension" + c.v
val Any.D: String get() = "any"; context(c: C<T>) val <T> Box<T>.D: String get() = "box" + c.v
enum class E : Box<Int> { A, B;
    context(x: C<String>, y: C<Int>) fun f() = B
    class N : Box<Int> { companion object { val B = "n" }; context(x: C<String>, y: C<Int>) fun f() = B + D }
}
fun main() { context(C("s"), C(2)) { println(E.A.f()); println(E.N().f()); println(E.N().D) } }
// CASE: hidden properties in each scope before an entry
// OPTIONS: -Xcompanion-blocks-and-extensions
fun t(x: String) = "String"; fun t(x: Any) = "Any"
class C
enum class E { A, B;
    class Member { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun f() = t(B) }
    class InCompanion { companion object { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun g() = t(B) }; fun f() = t(B) + g() }
    object InObject { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; class N { fun f() = t(B) } }
    class ByExtension { fun f() = t(B) }
    class InBlock { companion { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }; fun f() = t(B) }
    class ByStatic { fun f() = t(B) }
    class Cast : Open(); open class Open { fun f() = if (this is Cast) t(B) else "" }
    class Below : Block() { fun f() = t(B) }
    class Outer { companion object { val B: String = "outer" }; class N { companion { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: Any get() = 1 }; fun f() = t(B) } }
}
open class Block { companion { context(c: C) private val B: String get() = "private"; @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" } }
@Deprecated("", level = DeprecationLevel.HIDDEN) val E.ByExtension.B: String get() = "hidden"
@Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("ofCast") val E.Cast.B: String get() = "hidden"
@Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("ofStatic") companion val E.ByStatic.B: String get() = "hidden"
class Plain { companion { @Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }; fun f() = t(B) }
@get:JvmName("ofPlain") companion val Plain.B: Any get() = "extension"
fun main() {
    println(E.Member().f()); println(E.InCompanion().f()); println(E.InObject.N().f()); println(E.ByExtension().f()); println(E.InBlock().f())
    println(E.ByStatic().f()); println(E.Cast().f()); println(E.Below().f()); println(E.Outer.N().f()); println(Plain().f())
}
// CASE: hidden getters in each scope before an entry
// OPTIONS: -Xcompanion-blocks-and-extensions
fun t(x: String) = "String"; fun t(x: Any) = "Any"
enum class E { A, B;
    class Member { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun f() = t(B) }
    class InCompanion { companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; fun g() = t(B) }; fun f() = t(B) + g() }
    object InObject { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden"; class N { fun f() = t(B) } }
    class ByExtension { fun f() = t(B) }
    class InBlock { companion { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }; fun f() = t(B) }
    class ByStatic { fun f() = t(B) }
    class OnAccessor { val B: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"; fun f() = t(B) }
    class OfReceiver; fun g(o: OfReceiver) = with(o) { t(B) }
    class Cast : Open() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: String get() = "hidden" }
    open class Open { fun f() = if (this is Cast) t(B) else ""; fun g(c: Cast) = with(c) { t(B) } }
    class Outer { companion object { val B: String = "outer" }; class N { companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) val B: Any get() = 1 }; fun f() = t(B) } }
    companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) private val B: String get() = "hidden"; fun q() = t(B) }
}
@get:Deprecated("", level = DeprecationLevel.HIDDEN) val E.ByExtension.B: String get() = "hidden"
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("ofStatic") companion val E.ByStatic.B: String get() = "hidden"
@get:JvmName("ofReceiver") val E.OfReceiver.B: String @Deprecated("", level = DeprecationLevel.HIDDEN) get() = "hidden"
class Plain { companion { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("block $v") } }; fun f() = t(B); fun set() { B = "1"; Plain.B = "2" } }
@get:JvmName("ofPlain") @set:JvmName("setOfPlain") companion var Plain.B: Any get() = "extension"; set(v) { println("extension $v") }
fun main() {
    println(E.Member().f()); println(E.InCompanion().f()); println(E.InObject.N().f()); println(E.ByExtension().f()); println(E.InBlock().f())
    println(E.ByStatic().f()); println(E.Cast().f()); println(E.Open().g(E.Cast())); println(E.Outer.N().f()); println(E.q()); println(E.OnAccessor().f()); println(E.A.g(E.OfReceiver())); println(Plain().f()); Plain().set()
}
// CASE: assignments of properties with hidden getters
// OPTIONS: -Xcompanion-blocks-and-extensions
class R { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("receiver $v") } }
class S { var B: String get() = "outer"; set(v) { println("outer $v") } }
class X
@get:Deprecated("", level = DeprecationLevel.HIDDEN) var X.B: String get() = "hidden"; set(v) { println("extension $v") }
enum class E { A, B;
    fun one(r: R) { with(r) { B = "1" } }
    fun two(s: S, r: R) { with(s) { with(r) { B = "2"; println(B) } } }
    fun three(s: S, x: X) { with(s) { with(x) { B = "3"; println(B) } } }
    class Member { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("member $v") }; fun f() { B = "4"; println(B) } }
    class InCompanion { companion object { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("companion $v") } }; fun f() { B = "5"; println(B) } }
    class InBlock { companion { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("block $v") } }; fun f() { B = "6"; println(B) } }
    class ByExtension { fun f() { B = "7"; println(B) } }
    class ByStatic { fun f() { B = "8"; println(B) } }
    class Cast : Open() { @get:Deprecated("", level = DeprecationLevel.HIDDEN) var B: String get() = "hidden"; set(v) { println("cast $v") } }
    open class Open { fun f() { if (this is Cast) { B = "9"; println(B) } } }
}
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("e") @set:JvmName("setE") var E.ByExtension.B: String get() = "hidden"; set(v) { println("own extension $v") }
@get:Deprecated("", level = DeprecationLevel.HIDDEN) @get:JvmName("s") @set:JvmName("setS") companion var E.ByStatic.B: String get() = "hidden"; set(v) { println("static $v") }
fun main() {
    E.A.one(R()); E.A.two(S(), R()); E.A.three(S(), X()); E.Member().f(); E.InCompanion().f(); E.InBlock().f(); E.ByExtension().f(); E.ByStatic().f(); E.Cast().f()
}
// CASE: entries in the receiver of an assignment to a property of their name
class Box { var B = ""; var n = 0 }
fun pick(e: E): Box { println(e); return e.box }
fun branch(f: () -> E): Box = pick(f())
enum class E { A, B, n;
    companion object {
        @get:Deprecated("", level = DeprecationLevel.HIDDEN) private val B: E get() = A
        @get:Deprecated("", level = DeprecationLevel.HIDDEN) private val n: E get() = A
        fun f() { B.box.B = "1"; println(E.B.box.B); pick(B).B = "2"; branch { B }.B = "3"; println(E.B.box.B); B.B = "4" }
        fun g() { n.box.n = 1; n.box.n += 1; n.box.n++; println(E.n.box.n) }
    }
    val box = Box()
}
var E.B: String get() = ""; set(v) { println("$this $v") }
fun main() { E.f(); E.g() }
// CASE: context parameters with type parameters of the class
interface C<T>; class X<T> : C<T>; class Y<T> : C<T>
enum class E { A, B; class N<T> { context(c: C<T>) val B: String get() = "n"; context(x: X<T>, y: Y<T>) fun two() = B; context(x: X<T>) fun one() = B } }
fun main() { context(X<String>()) { println(E.N<String>().one()); context(Y<String>()) { println(E.N<String>().two()) } } }
// CASE: private properties beside others of one name in a companion block
// OPTIONS: -Xcompanion-blocks-and-extensions
class C
open class M { companion { val B: String get() = "public"; context(c: C) private val B: String get() = "private" } }
class O { companion { context(c: C) val B: String get() = "public"; private val B: String get() = "private" } }
open class P { companion { context(c: C) private val B: String get() = "private"; val B: String get() = "public" } }
companion val O.B: String get() = "extension"
@get:JvmName("ofP") companion val P.B: String get() = "extension"
enum class E { A, B; class N : M() { context(c: C) fun f() = B }; class Q : P() { fun f() = B } }
context(c: C) fun g() = M.B
fun main() { context(C()) { println(E.N().f()); println(g()) }; println(O.B); println(E.Q().f()); println(P.B) }
// CASE: a companion extension of the enum with the name of an entry
// OPTIONS: -Xcompanion-blocks-and-extensions
fun t(x: String) = "String"; fun t(x: Any) = "Any"
enum class E { A, B; fun f() = t(B) + t(E.B); class N { fun f() = t(B) + t(C) }; companion object { private val B = "cb"; fun q() = t(B) + t(E.B) } }
companion val E.B: String get() = "extension"
companion val E.C: String get() = "extension"
fun main() { println(E.A.f()); println(E.N().f()); println(E.q()); println(t(E.B)); println(E.C) }
// CASE: two static properties of one name that apply
// OPTIONS: -Xcompanion-blocks-and-extensions
// NAMES:
class X
enum class E { A, B; class M { companion { context(x: X) val B: String get() = "x"; val B: String get() = "plain" }; context(x: X) fun f(): Any = B; context(x: X) fun g(): Any = M.B; fun h(): Any = M.B } }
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
