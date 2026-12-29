// CASE: in lambdas that inline functions put into objects
// FILE: lib/Lib.kt
package lib
interface Named { fun name(): String }
open class Root { protected open fun up() = "root" }
open class Base : Root() {
    protected fun h(n: Int = 7) = n
    protected val w = 8
    protected var v = 1
    @JvmField protected var field = 10
    protected fun String.ext() = "$this!"
    protected suspend fun later() = "later"
    override fun up() = "base"
    companion object {
        @JvmStatic protected val p = 1
        @JvmStatic protected var q = 2
        @JvmStatic protected fun f(n: Int = 5) = n
        @JvmStatic protected fun String.e(a: Int, b: Long) = "$this$a$b"
    }
}
inline fun make(crossinline b: () -> Any): Any = object { override fun toString() = "<${b()}>" }
// FILE: Main.kt
import lib.*
import kotlin.coroutines.*

inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "[${b()}]" }
inline fun nested(crossinline b: () -> Any): Any = object { override fun toString() = { "(${b()})" }() }
inline fun twice(crossinline b: () -> Any): Any = plain { "${b()}${nested { b() }}" }
inline fun waits(crossinline b: suspend () -> Any): Any {
    var result: Any = "none"
    val block: suspend () -> Unit = { result = b() }
    block.startCoroutine(Continuation(EmptyCoroutineContext) { it.getOrThrow() })
    return result
}
class Host { inline fun member(crossinline b: () -> Any): Any = object : Named { override fun name() = "{${b()}}"; override fun toString() = name() } }

class Sub : Base() {
    override fun up() = "sub"
    fun members() {
        println(plain { h() }); println(plain { h(2) + w }); println(plain { v += 3; v++; v }); println(plain { field += 2; field })
        println(plain { "x".ext() }); println(plain { super.up() + up() }); println(plain { listOf(1, 2).map { it + h(it) } })
    }
    fun statics() {
        println(plain { p }); println(plain { q++; q += 2; q }); println(plain { f() + f(3) }); println(plain { "a".e(p, 2L) })
        println(make { "$p${q--}${f()}" + "b".e(3, 4L) })
    }
    fun inside() {
        println(nested { h() + p }); println(nested { "c".e(f(), 6L).ext() }); println(twice { v++ + q })
        println(plain { { h(4) + f(6) }() }); println(plain { object { override fun toString() = "${h(9)}${f(8)}" } }); println(Host().member { w + p })
        println(waits { later() + h() + q }); println(plain { nested { make { h() + q } } })
    }
    companion object { fun own() = plain { f(12) + p } }
    inner class Inner { fun all() = plain { h(13) + q } }
    class Nested { fun all() = plain { q } }
}
fun main() { val s = Sub(); s.members(); s.statics(); s.inside(); println(Sub.own()); println(s.Inner().all()); println(Sub.Nested().all()) }
// CASE: of inline members of other subclasses
inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "${b()}" }
open class Base {
    protected fun h() = 1
    internal inline fun later(): () -> Int = { h() }
    internal inline fun show() = plain { { h() }() }
    internal inline fun s(l: List<Int>) = l.sortedBy { it + h() }
}
class Host : Base()
open class OtherBase { protected fun k() = 7; internal inline fun show2() = plain { k() }; internal inline fun later2(): () -> Int = { k() } }
class OtherHost : OtherBase()
class Sub : Base() {
    fun t() = plain { later()() }
    fun u(host: Host) = plain { host.later()() }
    fun v() = plain { show() }
    fun w(host: Host) = plain { host.show() }
    fun x(host: Host) = plain { host.s(listOf(3, 1)) }
    fun y(host: OtherHost) = plain { "${host.show2()}${host.later2()()}" }
    fun z() = plain { h() }
}
fun main() { val s = Sub(); println(s.t()); println(s.u(Host())); println(s.v()); println(s.w(Host())); println(s.x(Host())); println(s.y(OtherHost())); println(s.z()) }
// CASE: of objects in inline members
inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "${b()}" }
interface Shown { fun x(): Int; fun y(): () -> Int; fun z(): Any }
open class Base { protected fun h() = 1; protected open fun o() = "Base" }
open class Host : Base() {
    override fun o() = "Host"
    private inline fun pv() = h()
    private inline fun pw(): () -> Int = { h() }
    private inline fun po(): Shown = object : Shown { override fun x() = h(); override fun y() = { h() }; override fun z() = plain { h() } }
    class N : Base() { fun t(x: Host) = plain { "${x.pv()}${x.pw()()}${x.po().x()}${x.po().y()()}${x.po().z()}" } }
    fun a() = plain { pv() }
    fun b() = plain { po().x() + pw()() }
    internal inline fun an(): Shown = object : Base(), Shown { override fun x() = h(); override fun y() = { h() }; override fun o() = "an"; override fun z() = plain { h().toString() + o() } }
}
class Sub : Host() { fun c() = plain { "${an().x()}${an().y()()}${an().z()}" }; override fun o() = "Sub" }
class Far { fun d(h: Host) = "${h.an().x()}${h.an().y()()}${h.an().z()}"; fun e(h: Host) = plain { "${h.an().x()}${h.an().y()()}${h.an().z()}" } }
fun main() { println(Host.N().t(Host())); println(Host().a()); println(Host().b()); println(Sub().c()); println(Far().d(Host())); println(Far().e(Sub())) }
// CASE: in suspend lambdas and sequences of inline members
import kotlin.coroutines.*
inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "${b()}" }
fun go(b: suspend () -> Any): Any? { var r: Any? = null; b.startCoroutine(Continuation(EmptyCoroutineContext) { r = it.getOrThrow() }); return r }
open class Base {
    protected fun h() = 1
    protected suspend fun sh() = 2
    internal inline fun later(): suspend () -> Int = { h() + sh() }
    internal inline fun gen() = sequence { yield(h()) }
    internal inline fun obj() = object { fun x() = h() }.x()
    internal inline fun named(crossinline f: (Int) -> Int) = plain { f(h()) }
}
class Sub : Base() {
    fun a() = plain { go(later())!! }
    fun b() = plain { gen().toList() }
    fun d() = plain { obj() }
    fun f() = plain { named { it + h() } }
    fun g() = plain { named { named { x -> x + it + h() }.toString().toInt() } }
}
class Other { fun a(b: Base) = plain { "${go(b.later())}${b.gen().toList()}${b.obj()}${b.named { it + 1 }}" } }
fun main() { val s = Sub(); println(s.a()); println(s.b()); println(s.d()); println(s.f()); println(s.g()); println(Other().a(s)) }
// CASE: of inline members in another package
// FILE: Base.kt
package base
inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "${b()}" }
open class Base {
    protected fun h() = 1
    protected var p = 5
    internal inline fun t() = plain { h() }
    internal inline fun u() = plain { f() }
    internal inline fun v() = plain { p += 1; p }
    internal inline fun w(): () -> Any = { h() + p }
    internal inline fun x() = plain { { h() }() }
    internal inline fun later(): () -> Int = { h() }
    companion object { @JvmStatic protected fun f() = 2; @JvmStatic protected var q = 6; internal inline fun g() = plain { f() + q } }
}
open class Near : Base() { internal inline fun near() = plain { h() + f() }; internal inline fun near2(): () -> Int = { h() + p } }
// FILE: Main.kt
import base.Base
import base.Near
import base.plain
inline fun outer(crossinline b: () -> Any): Any = plain { b() }
class Sub : Base() {
    fun t1() = plain { later()() }
    fun u1() = plain { "${t()}${x()}${w()()}" }
    internal inline fun mine() = plain { h() + f() }
    fun v1() = plain { mine() }
    fun w2() = outer { h() }
    fun x2() = outer { mine() }
}
class Far : Near() { fun a() = plain { "${near()}${near2()()}" }; fun b() = near(); fun c() = near2() }
fun main() {
    println(Base().t()); println(Base().u()); println(Base().v()); println(Base().w()()); println(Base().x()); println(Base.g())
    println(Near().near()); println(Near().near2()())
    val s = Sub(); println(s.t1()); println(s.u1()); println(s.mine()); println(s.v1()); println(s.w2()); println(s.x2())
    val f = Far(); println(f.a()); println(f.b()); println(f.c()())
}
// CASE: operators
// FILE: Base.kt
package base
inline fun plain(crossinline b: () -> Any): Any = object { override fun toString() = "${b()}" }
open class Base {
    protected operator fun iterator() = listOf(1, 2).iterator()
    protected operator fun contains(i: Int) = i == 1
    protected operator fun get(i: Int) = i
    protected operator fun plus(i: Int) = i + 10
    protected operator fun invoke() = "inv"
    protected operator fun component1() = "c1"
    protected operator fun compareTo(o: Base) = 0
    protected var d by Del()
    companion object { @JvmStatic protected operator fun get(i: String) = i + 1 }
}
class Del { var v = 1; operator fun getValue(a: Any?, b: Any?) = v; operator fun setValue(a: Any?, b: Any?, i: Int) { v = i } }
class Loop { companion object { @JvmStatic operator fun iterator() = listOf(5, 6).iterator() } }
open class Lazy2 { protected val x by lazy { "x" } }
// FILE: Main.kt
import base.*
class Sub : Base() {
    fun t() = plain { var n = 0; for (x in this@Sub) n += x; n }
    fun u() = plain { "${1 in this@Sub}${this@Sub[4]}${this@Sub + 1}${this@Sub()}${this@Sub <= this@Sub}" }
    fun v() = plain { val (a) = this@Sub; d = 5; d += 1; "$a$d" }
    fun w() = plain { var n = 0; for (x in Loop) n += x; "$n${Base["c"]}" }
    fun direct(): String { var n = 0; for (x in this) n += x; val (a) = this; d = 3; return "$n${1 in this}${this[4]}${this + 1}${this()}$a$d" }
}
class Sub2 : Lazy2() { fun a() = plain { x } }
fun main() { val s = Sub(); println(s.t()); println(s.u()); println(s.v()); println(s.w()); println(s.direct()); println(Sub2().a()); var n = 0; for (x in Loop) n += x; println(n) }
