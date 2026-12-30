// CASE: renamed_fields
import kotlin.reflect.KProperty

interface I { fun f(): Int = 7 }
class D { operator fun getValue(t: Any?, p: KProperty<*>) = "prop:${p.name}" }
class D2(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = "$v:${p.name}" }

class PrivateBesideConst {
    private val x = 1
    fun read() = "$x:${PrivateBesideConst.x}"
    companion object { const val x = 2 }
}

class PublicBesideJvmField {
    val x = 10
    fun read() = "$x:${PublicBesideJvmField.x}"
    companion object { @JvmField val x = 20 }
}

open class ProtectedBesideConst {
    protected val x = 3
    fun read() = "$x:${ProtectedBesideConst.x}"
    companion object { const val x = 4 }
}

class SubProtected : ProtectedBesideConst() {
    fun subRead() = x
}

object ObjInstance {
    val INSTANCE = this
    val tag = "ok"
}

class Outer {
    val outerVal = "out"
    inner class Inner {
        val `this$0` = "prop"
        fun check() = "${`this$0`}:$outerVal"
    }
    inner class InnerJvmField {
        @JvmField val `this$0` = "jf"
        fun check() = "${`this$0`}:$outerVal"
    }
}

class Deleg(i: I) : I by i {
    val `$$delegate_0` = "del"
    fun check() = "${`$$delegate_0`}:${f()}"
}

class DelegJvm(i: I) : I by i {
    @JvmField val `$$delegate_0`: I = i
    fun check() = "${`$$delegate_0`.f()}:${f()}"
}

class DelegByProp(val x: I) : I by x {
    fun check() = "${x.f()}:${f()}:${DelegByProp.x}"
    companion object { const val x = 99 }
}

class DelegByDollarProp(val `$$x`: I) : I by `$$x` {
    fun check() = "${`$$x`.f()}:${f()}:${DelegByDollarProp.`$$x`}"
    companion object { const val `$$x` = 1 }
}

class DelegByPrefixProp(val `$$delegate_foo`: I) : I by `$$delegate_foo` {
    fun check() = "${`$$delegate_foo`.f()}:${f()}:${DelegByPrefixProp.`$$delegate_foo`}"
    companion object { const val `$$delegate_foo` = 2 }
}

class ImplI(val tag: String) : I { override fun f() = tag.length }

class DelegSubType(
    i: ImplI,
    @JvmField val `$$delegate_0`: String,
    val `$$delegate_0$1`: I,
) : I by i {
    fun check() = "${f()}:${`$$delegate_0`}:${`$$delegate_0$1`.f()}"
}

class DelegNothing(
    @JvmField val `$$delegate_0`: String,
    val `$$delegate_0$1`: I,
) : I by TODO()

class DelegCompPrivate(i: I) : I by i {
    fun check() = "${f()}:${`$$delegate_0`.f()}"
    companion object { val `$$delegate_0`: I = object : I { override fun f() = 21 } }
}

class DelegThreeWay(i: I) : I by i {
    val `$$delegate_0`: I = object : I { override fun f() = 31 }
    fun check() = "${f()}:${`$$delegate_0`.f()}:${DelegThreeWay.`$$delegate_0`.f()}"
    companion object { @JvmField val `$$delegate_0`: I = object : I { override fun f() = 32 } }
}

class DelegPropCompPrivate {
    val p: String by D()
    fun check() = "$p:${`$$delegatedProperties`.size}"
    companion object { val `$$delegatedProperties`: Array<KProperty<*>> = emptyArray() }
}

class Bar
class LBar
class NoAmbiguousFieldSig {
    @JvmField val xL = Bar()
    @JvmField val x = LBar()
    fun check() = "${xL::class.simpleName}:${x::class.simpleName}"
}

enum class EnumClashingPriv {
    A;
    private val `$VALUES` = "v"
    private val `$ENTRIES` = "e"
    fun check() = "${`$VALUES`}:${`$ENTRIES`}:$name"
}

enum class EnumClashingVisible {
    A;
    companion object {
        @JvmField val `$VALUES` = emptyArray<EnumClashingVisible>()
        @JvmField val `$ENTRIES`: kotlin.enums.EnumEntries<EnumClashingVisible> = entries
    }
}

class EscapedCompanion {
    companion object `A$B` {
        @JvmField val B: `A$B`? = null
        fun check() = "${B == null}:${this::class.simpleName}"
    }
}

class CompPrivateCompanion {
    companion object {
        private val Companion = this
        fun check() = Companion === this
    }
}

class DelegProp {
    val `$$delegatedProperties` = "dp"
    val p: String by D()
    fun check() = "${`$$delegatedProperties`}:$p"
}

class DelegPropJvm {
    @JvmField val `$$delegatedProperties`: String = "dpj"
    val p: String by D()
    fun check() = "${`$$delegatedProperties`}:$p"
}

class Extd {
    val String.x by D2("se")
    val Int.x by D2("ie")
    fun check() = "${"a".x}:${1.x}:${Extd.x}"
    companion object { val x by D2("c") }
}

class Extd2 {
    val String.x by D2("se")
    val x by D2("m")
    fun check() = "${"a".x}:$x:${Extd2.x}"
    companion object { val x by D2("c") }
}

class InternalLateinit {
    internal lateinit var x: String
    fun check() = "$x:${InternalLateinit.x}"
    companion object { internal lateinit var x: String }
}

class PrivateSetLateinit {
    lateinit var x: String
        private set
    fun init(v: String) { x = v }
    fun check() = "$x:${PrivateSetLateinit.x}"
    companion object { lateinit var x: String }
}

class DiffDescLateinit {
    lateinit var x: String
    fun check() = "$x:${DiffDescLateinit.x}"
    companion object { lateinit var x: CharSequence }
}

@JvmInline value class ValueBesideConst(val x: Int) {
    fun read() = "$x:${ValueBesideConst.x}"
    companion object { const val x = 42 }
}

fun main() {
    println(PrivateBesideConst().read())
    println(PublicBesideJvmField().read())
    println(ProtectedBesideConst().read())
    println(SubProtected().subRead())
    println("${ObjInstance.INSTANCE === ObjInstance}:${ObjInstance.tag}")
    println(Outer().Inner().check())
    val jf = Outer().InnerJvmField()
    println("${jf.`this$0`}:${jf.check()}")
    println(Deleg(object : I {}).check())
    println(DelegJvm(object : I { override fun f() = 11 }).check())
    println(DelegByProp(object : I {}).check())
    println(DelegByDollarProp(object : I { override fun f() = 13 }).check())
    println(DelegByPrefixProp(object : I { override fun f() = 14 }).check())
    println(DelegSubType(ImplI("sub"), "hi", ImplI("other")).check())
    println(try { DelegNothing("x", ImplI("a")).f().toString() } catch (e: NotImplementedError) { "todo" })
    println(DelegCompPrivate(object : I { override fun f() = 20 }).check())
    println(DelegThreeWay(object : I { override fun f() = 30 }).check())
    println(DelegProp().check())
    println(DelegPropJvm().check())
    println(DelegPropCompPrivate().check())
    println(NoAmbiguousFieldSig().check())
    println(EnumClashingPriv.A.check())
    println("${EnumClashingVisible.A}:${EnumClashingVisible.`$VALUES`.size}:${EnumClashingVisible.entries.size}")
    println(EscapedCompanion.`A$B`.check())
    println(CompPrivateCompanion.check())
    println(Extd().check())
    println(Extd2().check())
    val il = InternalLateinit()
    il.x = "inst"
    InternalLateinit.x = "comp"
    println(il.check())
    val psl = PrivateSetLateinit()
    psl.init("ps")
    PrivateSetLateinit.x = "comp2"
    println(psl.check())
    val ddl = DiffDescLateinit()
    ddl.x = "str"
    DiffDescLateinit.x = "cs"
    println(ddl.check())
    val v: Any = ValueBesideConst(5)
    println("${(v as ValueBesideConst).read()}:$v")
}

// CASE: clash_lateinit
// REJECT: platform declaration clash
class ClashLateinit {
    lateinit var x: String
    companion object { lateinit var x: String }
}

// CASE: clash_jvmfield_lateinit
// REJECT: platform declaration clash
class ClashJvmFieldLateinit {
    @JvmField val x: String = ""
    companion object { lateinit var x: String }
}

// CASE: clash_lateinit_const
// REJECT: platform declaration clash
class ClashLateinitConst {
    lateinit var x: String
    companion object { const val x: String = "" }
}

// CASE: clash_protected_lateinit
// REJECT: platform declaration clash
open class ClashProtectedLateinit {
    protected lateinit var x: String
    companion object { lateinit var x: String }
}

// CASE: clash_enum_entry_jvmfield
// REJECT: platform declaration clash
enum class ClashEnumEntry {
    A;
    companion object { @JvmField val A: ClashEnumEntry? = null }
}

// CASE: clash_companion_lateinit
// REJECT: platform declaration clash
class ClashCompanionField {
    companion object { lateinit var Companion: ClashCompanionField.Companion }
}

// CASE: clash_delegate_suffix_priv
// REJECT: platform declaration clash
interface I { fun f(): String }
class ClashDelegateSuffixPriv(i: I) : I by i {
    @JvmField val `$$delegate_0` = i
    val `$$delegate_0$1` = i
}

// CASE: clash_delegate_suffix_vis
// REJECT: platform declaration clash
interface I { fun f(): String }
class ClashDelegateSuffixVis(i: I) : I by i {
    @JvmField val `$$delegate_0` = i
    @JvmField val `$$delegate_0$1` = i
}

// CASE: clash_annotated_enum_entry
// REJECT: platform declaration clash
annotation class Ann
enum class ClashAnnEnum {
    @Ann
    A;
    companion object { @JvmField val A: ClashAnnEnum? = null }
}

// CASE: clash_delegate_suffix_ctor
// REJECT: platform declaration clash
interface I { fun f(): String }
class ClashDelegateSuffixCtor(
    i: I,
    @JvmField val `$$delegate_0`: I,
    val `$$delegate_0$1`: I
) : I by i

// CASE: clash_delegate_suffix_comp
// REJECT: platform declaration clash
interface I { fun f(): String }
class ClashDelegateSuffixComp(i: I) : I by i {
    @JvmField val `$$delegate_0`: I = i
    companion object {
        @JvmField val `$$delegate_0$1`: I = object : I { override fun f() = "" }
    }
}

// CASE: clash_enum_values_suffix_comp
// REJECT: platform declaration clash
enum class ClashValuesSuffixComp {
    A;
    companion object {
        @JvmField val `$VALUES` = emptyArray<ClashValuesSuffixComp>()
        @JvmField val `$VALUES$1` = emptyArray<ClashValuesSuffixComp>()
    }
}

// CASE: clash_enum_values_suffix_inst
// REJECT: platform declaration clash
enum class ClashValuesSuffixInst {
    A;
    val `$VALUES$1` = emptyArray<ClashValuesSuffixInst>()
    companion object {
        @JvmField val `$VALUES` = emptyArray<ClashValuesSuffixInst>()
    }
}

// CASE: escaped_companion_lib
// FILE: lib/l/Lib.kt
package l
class R {
    companion object `A$B` {
        @JvmField val B: `A$B`? = null
        fun check() = "ok"
    }
}
class `A$B` {
    class C { fun hi() = "abc" }
    fun tag() = "ab"
}
fun makeOuter(): `A$B` = `A$B`()
fun makeInner(): `A$B`.C = `A$B`.C()
// FILE: Main.kt
import l.R
import l.`A$B`
import l.makeOuter
import l.makeInner
fun useOuter(x: `A$B`) = x.tag()
fun useInner(x: `A$B`.C) = x.hi()
fun main() {
    println("${R.B == null}:${R.check()}:${R.`A$B`.check()}:${useOuter(makeOuter())}:${useInner(makeInner())}")
}

// CASE: clash_delegate_suffix_nothing
// REJECT: platform declaration clash
interface I { fun f(): String }
class ClashDelegateSuffixNothing(
    @JvmField val `$$delegate_0`: String,
    val `$$delegate_0$1`: Void?,
) : I by TODO()

// CASE: clash_delegate_suffix_subtype
// REJECT: platform declaration clash
interface I { fun f(): String }
class Impl : I { override fun f() = "ok" }
class ClashDelegateSuffixSub(
    i: Impl,
    @JvmField val `$$delegate_0`: String,
    val `$$delegate_0$1`: Impl,
) : I by i

// CASE: clash_delegated_properties_suffix
// REJECT: platform declaration clash
import kotlin.reflect.KProperty
class D { operator fun getValue(t: Any?, p: KProperty<*>) = p.name }
class ClashDelegatedPropsSuffix {
    @JvmField val `$$delegatedProperties` = "taken"
    @JvmField val `$$delegatedProperties$1`: Array<KProperty<*>> = emptyArray()
    val x by D()
}

// CASE: clash_of_renamed_fields
// REJECT: the same JVM signature
import kotlin.reflect.KProperty
interface I { fun f(): Int = 7 }
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = "$v:${p.name}" }
val ii = object : I {}
object A : I by ii { private val `$$delegate_0` = ii; private val `$$delegate_0$1` = ii }
class B { companion object {
   private val x = 1
   private val `x$1` = 2 }
   private val x = 1 }
class B2 { companion object {
   private val x = 1
   }
   private val x = 1
   private val `x$1` = 2 }
class B3 { 
   private val `x$1` = 2 
   companion object {
   @JvmField val x = 1
   }
   @Suppress("a")
   private val x = 1
 }
enum class E { P; 
  private val `$VALUES$1` = arrayOf<E>()
  private val `$VALUES` = arrayOf<E>() }
class F(private val `$$delegate_0`: I) : I by ii {
  private val `$$delegate_0$1` = ii }
class F2(private val `$$delegate_0`: I) : I by TODO() {
  private val `$$delegate_0$1` = ii }
class F3(@JvmField val `$$delegate_0`: String) : I by TODO() {
  private val `$$delegate_0$1` = ii }
class G { val p by D("a")
  private val `$$delegatedProperties` = arrayOf<KProperty<*>>()
  private val `$$delegatedProperties$1` = arrayOf<KProperty<*>>() }
class H {

}
class K { 
  private val x = 1
  private val `x$1` = ""
  companion object { const val x = 1 } }
class Bl { private val x = 1
  private val `x$1` = 1
  private val String.x get() = 1
  companion object { private const val x = 2 } }
class M { private val x = 1
  @JvmField val `x$1` = 1
  companion object { private const val x = 2 } }
val loc = object : I by ii { private val `$$delegate_0` = ii
   private val `$$delegate_0$1` = ii }
fun main() {}

// CASE: clash_of_renamed_delegates
// REJECT: the same JVM signature
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = "$v:${p.name}" }
class X { val x by D("a")
  fun s() = `x$delegate`
}
val y by D("a")

fun f() { val l by D("a")
  
}
class S { val x by D("a"); fun `x$delegate`() = 1 }
val `x$delegate` = "outer"
class T { val x by D("a"); val r: String = `x$delegate` }
class U { val `x$delegate` by D("a"); val x by D("b"); private val `x$delegate$delegate` = D("a") }
class V { val x by D("a"); private val `x$delegate` = D("b"); private val `x$delegate$1` = D("c") }
val w by D("a"); private val `w$delegate` = D("b"); private val `w$delegate$1` = D("c")
fun main() {}

// CASE: clash_of_a_renamed_instance
// REJECT: the same JVM signature
object Ob { private val INSTANCE = 3; private val `INSTANCE$1` = 4; fun s() = INSTANCE + `INSTANCE$1` }
fun main() { println(Ob.s()) }

// CASE: delegate_beside_its_name
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = "$v:${p.name}" }
val x by D("a"); private val `x$delegate` = "q"
private val `y$delegate` = D("r"); val y by D("b")
class X { private val `z$delegate` = 5; val z by D("c"); fun s() = z + `z$delegate` }
object O { val x by D("o"); private val `x$delegate` = "oq"; fun s() = x + `x$delegate` }
class C { companion object { val x by D("co"); private val `x$delegate` = "cq"; fun s() = x + `x$delegate` } }
class L { val x by lazy { "l" }; val `x$delegate` = "lq"; fun s() = x + `x$delegate` }
class P(val `x$delegate`: String) { val x by D("p"); fun s() = x + `x$delegate` }
class Q0(var n: Int) { operator fun getValue(t: Any?, p: KProperty<*>) = n; operator fun setValue(t: Any?, p: KProperty<*>, v: Int) { n = v } }
class Q { var x by Q0(1)
  var `x$delegate` = 3; fun s(): Int { x = 9; `x$delegate` = 8; return x * 10 + `x$delegate` } }
fun main() { println(x + `x$delegate`); println(y + `y$delegate`.v); println(X().s()); println(O.s()); println(C.s()); println(L().s()); println(P("pp").s()); println(Q().s())
 fun loc(): String { val x by D("loc"); val `x$delegate` = "lq"; return x + `x$delegate` }; println(loc()) }

// CASE: delegate_has_no_name
// REJECT: unresolved reference
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = "$v:${p.name}" }
class X { val x by D("a")
  fun s() = `x$delegate`
}
val y by D("a")
val z = `y$delegate`
fun f() { val l by D("a")
  println(`l$delegate`)
}
class S { val x by D("a"); fun `x$delegate`() = 1 }
val `x$delegate` = "outer"
class T { val x by D("a"); val r: String = `x$delegate` }
class U { val `x$delegate` by D("a"); val x by D("b"); private val `x$delegate$delegate` = D("a") }
class V { val x by D("a"); private val `x$delegate` = D("b"); private val `x$delegate$1` = D("c") }
val w by D("a"); private val `w$delegate` = D("b"); private val `w$delegate$1` = D("c")
fun main() {}

// CASE: delegate_of_nothing
interface I { fun f(): Int = 7 }
class A : I by TODO()
class A2(private val `$$delegate_0`: I) : I by TODO()
class A3 : I by throw Exception()
fun main() { for (c in listOf(A::class.java, A2::class.java, A3::class.java)) c.declaredFields.forEach { println(it) } }

// CASE: delegates_of_a_serializable_class
// PLUGIN: serialization
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
class A(val a: Int) {
    private val b by lazy { a + 1 }
    val c by lazy { b + 1 }
    fun sum() = a + b + c
}
fun main() {
    println(Json.decodeFromString<A>("{\"a\": 1}").sum())
    println(A(2).sum())
}

// CASE: delegate_beside_a_variable
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = v }
val x by D("a")
var `x$delegate` = "b"
    set(v) { field = "set:$v" }
fun main() {
    `x$delegate` = "c"
    println(x + ":" + `x$delegate`)
}

// CASE: delegate_beside_a_variable_of_another_file
// FILE: A.kt
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = v }
val x by D("a")
var `x$delegate` = "b"
// FILE: Main.kt
fun main() {
    `x$delegate` = "c"
    println(x + ":" + `x$delegate`)
}

// CASE: delegate_beside_a_captured_variable
import kotlin.reflect.KProperty
class D(val v: String) { operator fun getValue(t: Any?, p: KProperty<*>) = v }
fun test(): String {
    val `x$delegate` = D("cap")
    val o = object {
        val `$x` by D("in")
        fun run() = `x$delegate`.v + ":" + `$x`
    }
    return o.run()
}
fun main() { println(test()) }

// CASE: property_named_like_the_references
import kotlin.reflect.KProperty
@JvmField val `$$delegatedProperties`: Array<KProperty<*>> = emptyArray()
class D { operator fun getValue(t: Any?, k: KProperty<*>) = k.name }
val x by D()
fun main() { println(x); println(`$$delegatedProperties`.size) }

// CASE: property_named_like_the_references_of_none
private val `$$delegatedProperties` = 1
val x by lazy { "x" }
fun main() { println(Class.forName("MainKt").getDeclaredField("\$\$delegatedProperties").name) }
