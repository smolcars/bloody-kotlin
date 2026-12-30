// CASE: indy
// OPTIONS: -jvm-target 9
interface Named
@JvmInline value class Name(val s: String) : Named { override fun toString() = "Name:$s" }
@JvmInline value class NName(val s: String?) : Named { override fun toString() = "NName:$s" }
@JvmInline value class Size(val value: Double) : Named { override fun toString() = "Size:$value" }
@JvmInline value class BoxInt(val value: Int) : Named { override fun toString() = "BoxInt:$value" }
@JvmInline value class BoxAny(val value: Any?) : Named { override fun toString() = "BoxAny:$value" }

fun <T : Name> tName(t: T) = "x=$t"
fun <T : Name?> tNameNull(t: T) = "x=$t"
fun <T : NName> tNName(t: T) = "x=$t"
fun <T : Size> tSize(t: T) = "x=$t"
fun <T : Size> tSizeToString(t: T) = "x=${t.toString()}"
fun <T : Size> tSizeEmpty(t: T) = "" + t
fun <T : Size> tSizeSingle(t: T) = "$t"
fun <T : Size?> tSizeNull(t: T) = "x=$t"
fun <T : BoxInt> tInt(t: T) = "x=$t"
fun <T : BoxAny> tAny(t: T) = "x=$t"
fun <T : Named> tNamed(t: T) = "x=$t"
fun <T> tUnbounded(t: T) = "x=$t"
fun <T> gid(x: T): T = x
class GenBox<T>(val v: T)
class Bs<T : Size>(val t: T) { fun g() = "x=${this.t}" }
inline fun <reified T> showReified(v: BoxInt) = "r=${v as T}"
fun <T> showNonReified(v: BoxInt) = "nr=${v as T}"
fun <T : Size> tVararg(vararg t: T) = "x=${t[0]}"
fun <T : Size> tArray(t: Array<T>) = "x=${t[0]}"
fun <T : Size> tNullBang(t: T?) = "x=${t!!}"
fun <T : Size> tJoin(vararg t: T) = t.joinToString { "i=$it" }
fun <T : Size> tCapture(t: T): String { val fn: () -> String = { "c=$t" }; return fn() }
fun <T : Size> tParamLambda(t: T): String { val fn: (T) -> String = { "p=$it" }; return fn(t) }
fun <T : Name> tNameParamLambda(t: T): String { val fn: (T) -> String = { "np=$it" }; return fn(t) }
fun <T : Name> tNameParamAs(t: T): String { val fn: (T) -> String = { "npa=${it as Any}" }; return fn(t) }
fun <T : Name> tNameNested(t: T): String { val fn: (T) -> String = { x -> val g: () -> String = { "nn=$x" }; g() }; return fn(t) }
fun <T : Name> tNameRecv(t: T): String { val fn: T.() -> String = { "nr=$this" }; return t.fn() }
fun <T : Name> tNameJoin(vararg t: T) = t.joinToString { "nj=$it" }
fun <T : Name> tNameVarCap(t: T): String { var v = t; val fn: () -> String = { v = t; "nvc=$v" }; return fn() }
fun <T : Size> tSizeNested(t: T): String { val fn: (T) -> String = { x -> val g: () -> String = { "sn=$x" }; g() }; return fn(t) }
fun <T : Size> tSizeRecv(t: T): String { val fn: T.() -> String = { "sr=$this" }; return t.fn() }
fun <T : Size> tSizeAnonRecv(t: T): String {
    val fn: T.() -> String = fun T.(): String = "sar=$this"
    return t.fn()
}
fun <T : Size> tSizeObjCap(t: T): String { val fn: (T) -> String = { x -> object { fun r() = "soc=$x" }.r() }; return fn(t) }
fun <T : Size> tSizeLocalFun(t: T): String {
    val fn: (T) -> String = { x ->
        fun r() = "slf=$x"
        r()
    }
    return fn(t)
}
fun <T : Size> tSizeVarCap(t: T): String { var v = t; val fn: () -> String = { v = t; "svc=$v" }; return fn() }
fun <T : Size> tSizeVarCapRead(t: T): String { var v = t; val fn: () -> String = { "svcr=$v" }; v = t; return fn() }
fun <T : Size> tSizeVarCapInl(t: T): String { var v = t; return run { v = t; "svci=$v" } }
fun <T : Size> tSizeVarInlOnly(t: T): String { return run { var v = t; v = t; "svio=$v" } }
fun <T : Size> tSizeVarAfterInl(t: T): String { var v = t; run { v = t }; return "svai=$v" }
fun <T : Size> tSizeVarPlain(t: T): String { var v = t; v = t; return "svp=$v" }
fun <T : Size> tSizeVarCapAsAny(t: T): String { var a = t; val f = { "a=$a,${a as Any},${(a as Any?)!!}" }; a = t; return "${f()}:${a as Any}" }
fun <T : Name> tNameVarCapAsAny(t: T): String { var a = t; val f = { "na=$a,${a as Any}" }; a = t; return "${f()}:${a as Any}" }
fun <T : Size> tSizeLocalClassCap(t: T): String { var b = t; class L { fun r() = "slc=$b" }; b = t; return "${L().r()}:$b" }
fun <T : Name> tNameLocalClassCap(t: T): String { var b = t; class L { fun r() = "nlc=$b" }; b = t; return "${L().r()}:$b" }
fun <T : Size> tSizeDeferredVal(t: T): String { val c: T; run { c = t }; return "sdv=$c:${c as Any}" }
fun <T : Size> tSizeDeferredValPlain(t: T): String { val c: T; c = t; return "sdvp=$c" }
fun <T : Size> tSizeDeferredValReadCap(t: T, b: Boolean): String { val c: T; if (b) { c = t } else { c = t }; val f = { "inner=$c" }; return "${f()},outer=$c" }
fun <T : Name> tNameDeferredValReadCap(t: T): String { val c: T; c = t; val f = { "inner=$c" }; return "${f()},outer=$c" }
fun <T : Size> tSizeDestructVarCap(t: T): String { var (v, w) = t to 1; v = t; w++; val f = { "u=$v:${v as Any}" }; return "${f()}|$v:$w" }
fun <T : Size> tSizeDestructVarForEach(t: T): String { var (v) = listOf(t); listOf(1).forEach { v = t }; return "fe=$v:${v as Any}" }
fun <T : Size> tSizeParamWrappers(t: T): String { val f: (T) -> String = { "w=$it,${it!!},${it!! as Any},${it as T}" }; return f(t) }
fun sSerializableLam(s: Size): String { val f: (Size) -> String = @kotlin.jvm.JvmSerializableLambda { "ser=${it as Any}" }; return f(s) }
fun sNestedInSerializableLam(s: Size): String { val f: (Size) -> String = @kotlin.jvm.JvmSerializableLambda { x -> val g: (Size) -> String = { "$it,${it as Any}" }; g(x) }; return f(s) }
fun sParamAs(s: Size): String { val fn: (Size) -> String = { "spa=${it as Any}" }; return fn(s) }
fun sRecvAs(s: Size): String { val fn: Size.() -> String = { "sra=${this as Any}" }; return s.fn() }
fun sNestedAs(s: Size): String { val fn: (Size) -> String = { x -> val g: () -> String = { "sna=${x as Any}" }; g() }; return fn(s) }
fun sAnonAs(s: Size): String {
    val fn = fun(v: Size) = "saa=${v as Any}"
    return fn(s)
}
fun sSeqMap(s: Size): String = sequenceOf(s).map { "ssm=${it as Any?}" }.first()
fun sBangAs(s: Size): String { val fn: (Size) -> String = { "sba=${(it as Any?)!!}" }; return fn(s) }
fun sVarCapAs(s: Size): String { var v = s; val fn: () -> String = { v = s; "svca=${v as Any}" }; return fn() }
fun nParamAs(n: Name): String { val fn: (Name) -> String = { "npa=${it as Any}" }; return fn(n) }
fun nnParamAs(n: NName): String { val fn: (NName) -> String = { "nnpa=${it as Any}" }; return fn(n) }
inline fun sInlineRefOne(s: Size): String {
    val f: (Size) -> String = { "ir1=${it as Any}" }
    return f(s)
}
private inline fun sPrivInlineOne(s: Size): String {
    val f: (Size) -> String = { "ip1=${it as Any}" }
    return f(s)
}
inline fun <T : Size> sInlineGen(s: T): String {
    val f: (T) -> String = { "ig=$it,${it as Any}" }
    return f(s)
}
inline fun sMyRun(b: () -> String) = b()
inline fun sInlineRefNested(s: Size): String {
    val f: (Size) -> String = { x ->
        val g: (Size) -> String = { "irg=${it as Any}" }
        "irf=${x as Any}," + g(x)
    }
    return f(s)
}
inline fun sInlineDefault(s: Size, p: String = "x"): String {
    val f: (Size) -> String = { "val=${it as Any}" }
    return p + f(s)
}
inline fun sInlineNoinlineDefault(s: Size, noinline g: (Size) -> String = { "def=${it as Any}" }): String = g(s)
inline fun sInlineObj(s: Size): String {
    val o = object {
        fun go(x: Size): String {
            val f: (Size) -> String = { "obj=${it as Any}" }
            return f(x)
        }
    }
    return o.go(s)
}
inline fun sInlineSusp(s: Size): suspend () -> String = {
    val f: (Size) -> String = { "susp=${it as Any}" }
    f(s)
}
fun sCompareBy(s: Size): String {
    val out = mutableListOf<String>()
    val c1 = compareBy<Size> { out.add("c1=${it as Any}"); it.value }
    c1.compare(s, Size(2.0))
    val c2 = compareBy<Size> { x -> val f: (Size) -> String = { out.add("c2=${it as Any}"); "" }; f(x); x.value }
    c2.compare(s, Size(2.0))
    return out.joinToString(",")
}
fun sArity23(s: Size): String {
    val f: (Size, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> String =
        { a, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> "a23=${a as Any}" }
    return f(s, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21, 22)
}
fun mkName(): Name = Name("m")
fun mkSize(): Size = Size(2.0)

fun main() {
    val name = Name("hi")
    val nn: Name? = Name("hi")
    val nnull: Name? = null
    val size = Size(1.0)
    val sn: Size? = Size(1.0)
    val snull: Size? = null
    val bi = BoxInt(7)
    val ba = BoxAny(99)
    val nname = NName("nhi")
    val nnameNull = NName(null)
    val a1: Any? = name
    val a2: Any = name
    val a3: Named = name

    println("direct n: x=$name")
    println("direct nn: x=$nn")
    println("direct nnull: x=$nnull")
    println("direct s: x=$size")
    println("direct sn: x=$sn")
    println("direct bi: x=$bi")
    println("direct ba: x=$ba")
    println("direct nname: x=$nname")
    println("direct nnameNull: x=$nnameNull")
    println("n as Any?: x=${name as Any?}")
    println("n as Any: x=${name as Any}")
    println("n as Named: x=${name as Named}")
    println("nn as Any?: x=${nn as Any?}")
    println("nnull as Any?: x=${nnull as Any?}")
    println("nnull as Named: x=${nnull as Named}")
    println("s as Any?: x=${size as Any?}")
    println("s as Any: x=${size as Any}")
    println("s as Named: x=${size as Named}")
    println("sn as Any?: x=${sn as Any?}")
    println("snull as Any?: x=${snull as Any?}")
    println("bi as Any?: x=${bi as Any?}")
    println("ba as Any?: x=${ba as Any?}")
    println("nname as Any?: x=${nname as Any?}")
    println("nnameNull as Any?: x=${nnameNull as Any?}")
    println("mkName as Any?: x=${mkName() as Any?}")
    println("mkSize as Any?: x=${mkSize() as Any?}")
    println("nested as: x=${(name as Any) as Any?}")
    println("toString on as: x=${(name as Any?).toString()}")
    println("as Name: x=${name as Name}")
    println("as Name?: x=${name as Name?}")
    println("roundtrip: x=${(name as Any?) as Name}")
    println("empty+as: " + ("" + (name as Any?)))
    println("single as: " + "${name as Any?}")
    println("val Any?: x=$a1")
    println("val Any: x=$a2")
    println("val Named: x=$a3")
    println("as? Any: x=${name as? Any}")
    println("bad cast: " + try { "x=${name as String}" } catch (e: ClassCastException) { "cce" })
    println("tName: ${tName(name)}")
    println("tNameNull: ${tNameNull(name)}")
    println("tNName: ${tNName(nname)}")
    println("tSize: ${tSize(size)}")
    println("tSizeToString: ${tSizeToString(size)}")
    println("tSizeEmpty: ${tSizeEmpty(size)}")
    println("tSizeSingle: ${tSizeSingle(size)}")
    println("tSizeNull: ${tSizeNull(size)}")
    println("tInt: ${tInt(bi)}")
    println("tAny: ${tAny(ba)}")
    println("tNamed: ${tNamed(name)}")
    println("tUnbounded: ${tUnbounded(name)}")
    println("reified Any: ${showReified<Any>(bi)}")
    println("reified String: " + try { showReified<String>(bi) } catch (e: ClassCastException) { "cce" })
    println("nonReified Any: ${showNonReified<Any>(bi)}")
    val ln = listOf(name)
    val fn: () -> Name = { name }
    val an: Any = name
    println("list as Any: x=${ln[0] as Any}")
    println("first as Any?: x=${ln.first() as Any?}")
    println("genBox as Any: x=${GenBox(name).v as Any}")
    println("gid as Any: x=${gid(name) as Any}")
    println("let as Any: x=${name.let { it } as Any}")
    println("fn as Any: x=${fn() as Any}")
    println("smartCast as Any: " + if (an is Name) "x=${an as Any}" else "")
    println("list as Any toString: x=${(ln[0] as Any).toString()}")
    println("tVararg: ${tVararg(size)}")
    println("tArray: ${tArray(arrayOf(size))}")
    println("tNullBang: ${tNullBang(size)}")
    println("tJoin: ${tJoin(size)}")
    println("tCapture: ${tCapture(size)}")
    println("tParamLambda: ${tParamLambda(size)}")
    println("tNameParamLambda: ${tNameParamLambda(name)}")
    println("tNameParamAs: ${tNameParamAs(name)}")
    println("tNameNested: ${tNameNested(name)}")
    println("tNameRecv: ${tNameRecv(name)}")
    println("tNameJoin: ${tNameJoin(name)}")
    println("tNameVarCap: ${tNameVarCap(name)}")
    println("tSizeNested: ${tSizeNested(size)}")
    println("tSizeRecv: ${tSizeRecv(size)}")
    println("tSizeAnonRecv: ${tSizeAnonRecv(size)}")
    println("tSizeObjCap: ${tSizeObjCap(size)}")
    println("tSizeLocalFun: ${tSizeLocalFun(size)}")
    println("tSizeVarCap: ${tSizeVarCap(size)}")
    println("tSizeVarCapRead: ${tSizeVarCapRead(size)}")
    println("tSizeVarCapInl: ${tSizeVarCapInl(size)}")
    println("tSizeVarInlOnly: ${tSizeVarInlOnly(size)}")
    println("tSizeVarAfterInl: ${tSizeVarAfterInl(size)}")
    println("tSizeVarPlain: ${tSizeVarPlain(size)}")
    println("tSizeVarCapAsAny: ${tSizeVarCapAsAny(size)}")
    println("tNameVarCapAsAny: ${tNameVarCapAsAny(name)}")
    println("tSizeLocalClassCap: ${tSizeLocalClassCap(size)}")
    println("tNameLocalClassCap: ${tNameLocalClassCap(name)}")
    println("tSizeDeferredVal: ${tSizeDeferredVal(size)}")
    println("tSizeDeferredValPlain: ${tSizeDeferredValPlain(size)}")
    println("tSizeDeferredValReadCap: ${tSizeDeferredValReadCap(size, true)}")
    println("tNameDeferredValReadCap: ${tNameDeferredValReadCap(name)}")
    println("tSizeDestructVarCap: ${tSizeDestructVarCap(size)}")
    println("tSizeDestructVarForEach: ${tSizeDestructVarForEach(size)}")
    println("tSizeParamWrappers: ${tSizeParamWrappers(size)}")
    println("sSerializableLam: ${sSerializableLam(size)}")
    println("sNestedInSerializableLam: ${sNestedInSerializableLam(size)}")
    println("sParamAs: ${sParamAs(size)}")
    println("sRecvAs: ${sRecvAs(size)}")
    println("sNestedAs: ${sNestedAs(size)}")
    println("sAnonAs: ${sAnonAs(size)}")
    println("sSeqMap: ${sSeqMap(size)}")
    println("sBangAs: ${sBangAs(size)}")
    println("sVarCapAs: ${sVarCapAs(size)}")
    println("nParamAs: ${nParamAs(name)}")
    println("nnParamAs: ${nnParamAs(nname)}")
    val refOne: (Size) -> String = ::sInlineRefOne
    val refNested: (Size) -> String = ::sInlineRefNested
    println("sInlineRefOne: ${refOne(size)}")
    println("sInlineDirect: ${sInlineRefOne(size)}")
    println("sPrivInlineDirect: ${sPrivInlineOne(size)}")
    println("sInlineGen: ${sInlineGen(size)}")
    println("sMyRun: ${sMyRun { val f: (Size) -> String = { "mr=${it as Any}" }; f(size) }}")
    println("sInlineRefNested: ${refNested(size)}")
    val refDefault: (Size, String) -> String = ::sInlineDefault
    println("sInlineDefaultExp: ${sInlineDefault(size, "y")}")
    println("sInlineDefaultDef: ${sInlineDefault(size)}")
    println("sInlineDefaultRef: ${refDefault(size, "z")}")
    println("sInlineNoinlineDefault: ${sInlineNoinlineDefault(size)}")
    println("sInlineObj: ${sInlineObj(size)}")
    val suspBlock = sInlineSusp(size)
    @Suppress("UNCHECKED_CAST")
    val suspRes = (suspBlock as (kotlin.coroutines.Continuation<String>) -> Any?).invoke(object : kotlin.coroutines.Continuation<String> {
        override val context = kotlin.coroutines.EmptyCoroutineContext
        override fun resumeWith(result: Result<String>) {}
    })
    println("sInlineSusp: $suspRes")
    println("sCompareBy: ${sCompareBy(size)}")
    println("sArity23: ${sArity23(size)}")
    println("Bs: ${Bs(size).g()}")
    println("notNull as Any?: x=${(name as Any?)!!}")
    println("nn notNull as Any?: x=${(nn as Any?)!!}")
    println("nnull notNull as Any?: " + try { "x=${(nnull as Any?)!!}" } catch (e: NullPointerException) { "npe" })
    println("sn notNull as Any?: x=${(sn as Any?)!!}")
    println("sn!! as Any: x=${sn!! as Any}")
    println("nn!! as Any: x=${nn!! as Any}")
    println("notNull as Name?: x=${(name as Name?)!!}")
}

// CASE: builder18
// OPTIONS: -jvm-target 1.8
interface Named
@JvmInline value class Name(val s: String) : Named { override fun toString() = "Name:$s" }
@JvmInline value class Size(val value: Double) : Named { override fun toString() = "Size:$value" }
fun <T : Size> tSize(t: T) = "x=$t"
fun <T : Size> tSizeToString(t: T) = "x=${t.toString()}"
fun <T : Name> tName(t: T) = "x=$t"
fun main() {
    val name = Name("hi")
    val size = Size(1.0)
    println("x=${name as Any?}")
    println("x=${size as Any?}")
    println(tSize(size))
    println(tName(name))
}

// CASE: sam_default_disable
// OPTIONS: -jvm-target 17 -jvm-default=disable
@JvmInline value class Size(val value: Double) { override fun toString() = "Size:$value" }
fun interface GSam<T> {
    fun call(x: T): String
    fun other() = 42
}
fun main() {
    val f = GSam<Size> { "sam=${it as Any}" }
    val nested = GSam<Size> { x ->
        val g: (Size) -> String = { "g=${it as Any}" }
        "f=${x as Any}," + g(x)
    }
    println(f.call(Size(1.5)))
    println(nested.call(Size(1.5)))
}
