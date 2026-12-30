// A public inline function cannot call internal declarations of a friend library, unless they are @PublishedApi.
// LIBRARY: friend
// FILE: lib/Lib.kt
package lib
class Box {
    internal inline fun inlMember(f: () -> Int): Int = f() + 1
    internal fun plainMember(): Int = 2
    internal val prop: Int get() = 3
    @JvmField internal val jfield: Int = 7
    var pubGetIntSet: Int = 0
        internal set
    @PublishedApi internal inline fun pubInline(f: () -> Int): Int = f() + 10
    @PublishedApi internal fun pubPlain(): Int = 20
    @PublishedApi internal val pubProp: Int get() = 30
    internal companion object {
        val compVal: Int = 8
        const val COMP_CONST: Int = 9
    }
}
@JvmInline value class ValBox(internal val v: Int)
internal inline fun topInl(f: () -> Int): Int = f() + 4
internal val topVal: Int get() = 11
internal var topVar: Int = 12
internal const val TOP_CONST: Int = 13
internal inline val topInlVal: Int get() = 14
@PublishedApi internal val pubTopVal: Int get() = 15
var topPubGetIntSet: Int = 0
    internal set
internal class Hidden {
    fun ok(): Int = 5
}
class Outer {
    internal class HidNested {
        class Deep {
            fun d(): Int = 16
        }
    }
}
@PublishedApi internal class PubHidden {
    fun ok(): Int = 6
}
class PubComp {
    companion object {
        @PublishedApi internal const val CC: Int = 3
        @PublishedApi @JvmField internal val CJ: Int = 4
    }
}
object PubObj {
    @PublishedApi internal const val OC: Int = 6
    @PublishedApi @JvmField internal val OJ: Int = 7
}
interface PubIface {
    companion object {
        @PublishedApi internal const val IC: Int = 8
    }
}
internal enum class HidEnum {
    P, Q;
    companion object {
        const val EK: Int = 9
    }
}
// CASE: refused internal calls
// REJECT: public-API inline function cannot access non-public-API
// FILE: Main.kt
import lib.*
inline fun a(b: Box, f: () -> Int) = b.inlMember(f)
inline fun b(x: Box) = x.plainMember()
inline fun c(x: Box) = x.prop
inline fun d(f: () -> Int) = topInl(f)
inline fun e() = Hidden().ok()
inline fun f1() = topVal
inline fun f2() = topVar
inline fun f3() = TOP_CONST
inline fun f4() = topInlVal
inline fun f5(x: Box) = x.jfield
inline fun f6(v: ValBox) = v.v
inline fun f7(x: Box) { x.pubGetIntSet = 1 }
inline fun f8(x: Box) { x.pubGetIntSet++ }
inline fun f9() { topPubGetIntSet = 1 }
inline fun f10(): Any = Box
inline fun f11() = Box.COMP_CONST
inline fun f12() = Outer.HidNested.Deep().d()
inline fun f13(): Any = HidEnum.values()
inline fun f14(): Any = HidEnum.valueOf("P")
inline fun f15(): Any = HidEnum.entries
inline fun f16() = HidEnum.EK
// CASE: refused same-module internal and private setters
// REJECT: public-API inline function cannot access non-public-API
// FILE: Other.kt
class OtherBox {
    var c: Int = 0
}
internal var OtherBox.extHidden: Int
    get() = c
    set(v) { c = v }
var OtherBox.extIntSet: Int
    get() = c
    internal set(v) { c = v }
open class BaseOv {
    open var q: Int = 1
        internal set
}
class SubOv : BaseOv() {
    override var q: Int = 2
}
open class MBase {
    open var OtherBox.mExt: Int
        get() = c
        internal set(v) { c = v }
}
class MChild : MBase() {
    override var OtherBox.mExt: Int
        get() = c
        set(v) { c = v }
}
open class GParent<T> {
    open var T.ga: Int
        get() = 0
        internal set(v) {}
}
class GChild : GParent<OtherBox>() {
    override var OtherBox.ga: Int
        get() = c
        set(v) { c = v }
}
// FILE: Main.kt
class SrcBox {
    var a: Int = 0
        internal set
    var b: Int = 0
        private set
    @PublishedApi internal var privSet: Int = 0
        private set
    inline fun m() { b = 1 }
    inline fun m2() { privSet = 1 }
}
var srcTop: Int = 0
    internal set
var SrcBox.extInt: Int
    get() = 1
    internal set(v) {}
inline fun s1(x: SrcBox) { x.a = 1 }
inline fun s2(x: SrcBox) { x.a++ }
inline fun s3() { srcTop = 1 }
inline fun s4(x: SrcBox) { x.extInt = 2 }
inline fun s5(x: SrcBox) { x.extInt++ }
inline fun s6(x: OtherBox) { x.extHidden = 1 }
inline fun s7(x: OtherBox) { x.extIntSet = 2 }
inline fun s8(x: OtherBox) { x.extIntSet++ }
inline fun s9(x: SubOv) { x.q = 3 }
inline fun s10(s: MChild, o: OtherBox) { with(s) { o.mExt = 1 } }
inline fun s11(s: GChild, o: OtherBox) { with(s) { o.ga = 1 } }
// CASE: allowed PublishedApi calls and public getter of internal-setter property
// FILE: Other.kt
class OtherOk {
    var c: Int = 0
}
@PublishedApi internal var OtherOk.extPubOther: Int
    get() = c
    internal set(v) { c = v }
object ExtHost {
    @PublishedApi internal var OtherOk.memberExtPub: Int
        get() = c
        internal set(v) { c = v }
}
// FILE: Main.kt
import lib.*
class SrcOk {
    var a: Int = 1
        internal set
    @PublishedApi internal var c: Int = 0
        internal set
    @PublishedApi internal var d: Int = 0
        internal set(v) { field = v }
}
@PublishedApi internal var SrcOk.extPub: Int
    get() = c
    internal set(v) { c = v }
inline fun a(b: Box, f: () -> Int) =
    b.pubInline(f) + b.pubPlain() + b.pubProp + b.pubGetIntSet + pubTopVal + topPubGetIntSet +
    PubHidden().ok() + PubComp.CC + PubComp.CJ + PubObj.OC + PubObj.OJ + PubIface.IC
inline fun enumEntry(x: Any) = "${HidEnum.P.name}:${x == HidEnum.Q}"
inline fun srcOk(x: SrcOk, y: OtherOk): Int {
    x.c = x.a + 1
    x.c++
    x.d = x.c
    x.extPub += 2
    y.extPubOther = 3
    y.extPubOther++
    with(ExtHost) { y.memberExtPub += 4 }
    return x.c + x.d + y.c
}
fun main() {
    println("${a(Box()) { 1 }}:${enumEntry(HidEnum.Q)}:${srcOk(SrcOk(), OtherOk())}")
}
