// A private function value of a class beside a property of a smart-cast interface from a library.
// FILE: lib/Keys.kt
package libkeys

private const val PREFIX = "user_"
const val USER_ID = PREFIX + "id"

// FILE: lib/Lib.kt
package lib

import libkeys.USER_ID

private const val PREFIX = "order_"

typealias Handler = (Int) -> String
typealias NamedHandler = (id: Int) -> String

val libNamed: (id: Int) -> String = { "Sn$it" }
fun libMkNamed(): (id: Int) -> String = { "Sm$it" }
val libInferred = libMkNamed()
fun libInferredFun() = libMkNamed()
fun <T, U> libChoose(t: T, u: U): T = t

interface LibParent<T> { val lp: T }
interface LibMid<U> : LibParent<U>
interface LibMidNested<U> : LibParent<() -> U>
interface LibTwo<A, B> : LibParent<B>
interface LibSubNamed : LibParent<(id: Int) -> String>
interface LibSubMid : LibMid<(id: Int) -> String>
interface LibSubMidNested : LibMidNested<(id: Int) -> String>
interface LibNested<T> {
    val nf: () -> T
    val ng: (T) -> String
}
interface LibSubNested : LibNested<(id: Int) -> String>
interface LibInvBoxOwner {
    val joA: (Int) -> String
    val joC: (Any) -> String
}
class LibInvBox(val tag: String) { operator fun invoke(x: Int) = tag + x }

interface J {
    val f: (Int) -> String get() = { "J$it" }
    val g: (Any) -> String get() = { "Jg$it" }
    val h: (Int) -> String get() = { "Jh$it" }
    val nh: (Int) -> String get() = { "Jnh$it" }
    val jb: (id: Int) -> String get() = { "Jjb$it" }
    val ln: (Int) -> String get() = { "Jln$it" }
    val lm: (Int) -> String get() = { "Jlm$it" }
    val li: (Int) -> String get() = { "Jli$it" }
    val lif: (Int) -> String get() = { "Jlif$it" }
    val lc: (Int) -> String get() = { "Jlc$it" }
    val onSave: (done: suspend (Int) -> Unit) -> String get() = { "JonSave" }
    val susWrap: (suspend (id: Int) -> String) -> String get() = { "JsusWrap" }
    val susA: suspend (id: Int) -> String get() = { "JsusA$it" }
    val libConst: Function1<@ParameterName(USER_ID) Int, String> get() = { "JlibConst$it" }
    val nulLit: Function1<@ParameterName("\u0000abc:id") Int, String> get() = { "JnulLit$it" }
}

// FILE: JJ.java
import java.util.List;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
public interface JJ {
    Function1<Integer, String> getJf();
    Function1<? super Integer, String> getJwild();
    Function1<? super String, Unit> getJunit();
    Function1<List<String>, String> getJlist();
    Function0<List<String>> getJretList();
    Function1<Integer, String> getJnull();
    Function1<Integer, String> getJnamed();
    Function1<Integer, String> getJany();
    lib.LibInvBox getJbox();
}

// FILE: JO.java
import kotlin.jvm.functions.Function1;
public interface JO extends lib.LibInvBoxOwner {
    @Override Function1<Integer, String> getJoA();
    @Override Function1<Object, String> getJoC();
}

// FILE: JX.java
import kotlin.jvm.functions.Function1;
public interface JX {
    Function1<Integer, String> getJoA();
    Function1<Object, String> getJoC();
}

// FILE: JO2.java
public interface JO2 extends lib.LibInvBoxOwner, JX {}

// FILE: SrcJO.java
import kotlin.jvm.functions.Function1;
public interface SrcJO extends SrcKI {
    @Override Function1<Integer, String> getSkA();
    @Override Function1<Object, String> getSkC();
}

// FILE: Main.kt
import kotlin.coroutines.*
import lib.Handler
import lib.NamedHandler
import lib.J
import lib.LibParent
import lib.LibMid
import lib.LibMidNested
import lib.LibTwo
import lib.LibSubNamed
import lib.LibSubMid
import lib.LibSubMidNested
import lib.LibNested
import lib.LibSubNested
import lib.LibInvBox
import lib.libNamed
import lib.libMkNamed
import lib.libInferred
import lib.libInferredFun
import lib.libChoose

fun localNamed(): (id: Int) -> String = { "Sloc$it" }
interface SrcSub : LibParent<(id: Int) -> String>
interface SrcSubMid : LibMid<(id: Int) -> String>
interface SrcSubMidNested : LibMidNested<(id: Int) -> String>
interface SrcSubTwo : LibTwo<Int, (id: Int) -> String>
interface SrcSubNested : LibNested<(id: Int) -> String>
interface SrcKI {
    val skA: (Int) -> String
    val skC: (Any) -> String
}
interface K4 : JO2
interface SrcK4 : SrcJO

open class S {
    private val f: (Int) -> String = { "S$it" }
    private val g: (Int) -> String = { "Sg$it" }
    private val h: Handler = { "Sh$it" }
    private val nh: NamedHandler = { "Snh$it" }
    private val jb: (Int) -> String = { "Sjb$it" }
    private val ln = libNamed
    private val lm = libMkNamed()
    private val li = libInferred
    private val lif = libInferredFun()
    private val lc = libChoose<_, Int>(localNamed(), 1)
    private val onSave: (done: suspend (Int) -> Unit) -> String = { "SonSave" }
    private val susWrap: (suspend (id: Int) -> String) -> String = { "SsusWrap" }
    private val susA: suspend (id: Int) -> String = { "SsusA$it" }
    private val libConst: (user_id: Int) -> String = { "SlibConst$it" }
    private val nulLit: (id: Int) -> String = { "SnulLit$it" }
    private val lp: (id: Int) -> String = { "Slp$it" }
    private val nf: () -> (id: Int) -> String = { { "Snf$it" } }
    private val ng: ((id: Int) -> String) -> String = { "Sng" }
    private val jf: (Int) -> String = { "Sjf$it" }
    private val jwild: (Int) -> String = { "Sjwild$it" }
    private var junitLog = ""
    private val junit: (String) -> Unit = { junitLog += "S" }
    private val jlist: (List<String>) -> String = { "Sjlist" }
    private val jretList: () -> List<String> = { listOf("S") }
    private val jnull: (Int?) -> String = { "Sjnull" }
    private val jnamed: (id: Int) -> String = { "Sjnamed" }
    private val jany: (Any) -> String = { "Sjany" }
    private val jbox: LibInvBox = LibInvBox("Sjbox")
    private val joA: (Int) -> String = { "SjoA$it" }
    private val joC: (Int) -> String = { "SjoC$it" }
    private val skA: (Int) -> String = { "SskA$it" }
    private val skC: (Int) -> String = { "SskC$it" }
    fun same(s: S) = if (s is J) listOf(s.f(1), s.h(1), s.nh(1), s.jb(1), s.ln(1), s.lm(1), s.li(1), s.lif(1), s.lc(1), s.onSave {}, s.susWrap { "x" }, s.libConst(1), s.nulLit(1)).joinToString(" ") else "no"
    fun onThis() = if (this is J) listOf(f(1), h(1), nh(1), jb(1), ln(1), lm(1), li(1), lif(1), lc(1), onSave {}, susWrap { "x" }, libConst(1), nulLit(1)).joinToString(" ") else "no"
    suspend fun susCalls(s: S) = if (s is J && this is J) s.susA(1) + " " + susA(1) else "no"
    fun genericParentSrc(s: S) = if (s is SrcSub && this is SrcSub) s.lp(1) + " " + lp(1) else "no"
    fun genericParentLib(s: S) = if (s is LibSubNamed && this is LibSubNamed) s.lp(1) + " " + lp(1) else "no"
    fun midLib(s: S) = if (s is LibSubMid && this is LibSubMid) s.lp(1) + " " + lp(1) else "no"
    fun midSrc(s: S) = if (s is SrcSubMid && this is SrcSubMid) s.lp(1) + " " + lp(1) else "no"
    fun twoSrc(s: S) = if (s is SrcSubTwo && this is SrcSubTwo) s.lp(1) + " " + lp(1) else "no"
    fun nestedLib(s: S) = if (s is LibSubNested && this is LibSubNested) s.nf()(1) + " " + nf()(1) + " " + s.ng { "x" } + " " + ng { "x" } else "no"
    fun nestedSrc(s: S) = if (s is SrcSubNested && this is SrcSubNested) s.nf()(1) + " " + nf()(1) + " " + s.ng { "x" } + " " + ng { "x" } else "no"
    fun javaIface(s: S): String {
        if (!(s is JJ && this is JJ)) return "no"
        junitLog = ""
        s.junit("a"); junit("a")
        return listOf(
            s.jf(1), jf(1), s.jwild(1), jwild(1), junitLog,
            s.jlist(listOf("a")), jlist(listOf("a")),
            s.jretList()[0], jretList()[0],
            s.jnull(1), jnull(1), s.jnamed(1), jnamed(1), s.jany(1), jany(1),
            s.jbox(1), jbox(1)
        ).joinToString(" ")
    }
    fun javaOverride(s: S) = if (s is JO && this is JO) listOf(s.joA(1), joA(1), s.joC(1), joC(1)).joinToString(" ") else "no"
    fun javaMultiOverride(s: S) = if (s is JO2 && this is JO2) listOf(s.joA(1), joA(1), s.joC(1), joC(1)).joinToString(" ") else "no"
    fun javaSubOverride(s: S) = if (s is K4 && this is K4) listOf(s.joA(1), joA(1), s.joC(1), joC(1)).joinToString(" ") else "no"
    fun javaSrcOverride(s: S) = if (s is SrcJO && this is SrcJO) listOf(s.skA(1), skA(1), s.skC(1), skC(1)).joinToString(" ") else "no"
    fun javaSrcSubOverride(s: S) = if (s is SrcK4 && this is SrcK4) listOf(s.skA(1), skA(1), s.skC(1), skC(1)).joinToString(" ") else "no"
    fun wider(s: Any) = if (s is S && s is J) s.g(2) else "no"
}
open class SNestedMid {
    private val lp: () -> (id: Int) -> String = { { "Smn$it" } }
    fun midNestedLib(s: SNestedMid) = if (s is LibSubMidNested && this is LibSubMidNested) s.lp()(1) + " " + lp()(1) else "no"
    fun midNestedSrc(s: SNestedMid) = if (s is SrcSubMidNested && this is SrcSubMidNested) s.lp()(1) + " " + lp()(1) else "no"
}
class CNestedMid : SNestedMid(), LibSubMidNested, SrcSubMidNested {
    override val lp: () -> (id: Int) -> String get() = { { "Jmn$it" } }
}
class C : S(), J, SrcSub, LibSubNamed, LibSubMid, SrcSubMid, SrcSubTwo, LibSubNested, SrcSubNested, JJ, JO, JO2, K4, SrcJO, SrcK4 {
    override val lp: (id: Int) -> String get() = { "Jlp$it" }
    override val nf: () -> (id: Int) -> String get() = { { "Jnf$it" } }
    override val ng: ((id: Int) -> String) -> String get() = { "Jng" }
    override fun getJf(): (Int) -> String = { "Jjf$it" }
    override fun getJwild(): (Int) -> String = { "Jjwild$it" }
    override fun getJunit(): (String) -> Unit = { print("Junit!") }
    override fun getJlist(): (List<String>) -> String = { "Jjlist" }
    override fun getJretList(): () -> List<String> = { listOf("J") }
    override fun getJnull(): (Int) -> String = { "Jjnull" }
    override fun getJnamed(): (Int) -> String = { "Jjnamed" }
    override fun getJany(): (Int) -> String = { "Jjany" }
    override fun getJbox(): LibInvBox = LibInvBox("Jjbox")
    override val joA: (Int) -> String get() = { "JjoA$it" }
    override val joC: (Any) -> String get() = { "JjoC$it" }
    override val skA: (Int) -> String get() = { "JskA$it" }
    override val skC: (Any) -> String get() = { "JskC$it" }
}

fun main() {
    val c = C()
    println(c.same(c))
    println(c.onThis())
    println(c.genericParentSrc(c) + " | " + c.genericParentLib(c) + " | " + c.midLib(c) + " | " + c.midSrc(c) + " | " + c.twoSrc(c))
    println(c.nestedLib(c) + " | " + c.nestedSrc(c))
    val cm = CNestedMid()
    println(cm.midNestedLib(cm) + " | " + cm.midNestedSrc(cm))
    println(c.javaIface(c))
    println(c.javaOverride(c) + " | " + c.javaMultiOverride(c) + " | " + c.javaSubOverride(c) + " | " + c.javaSrcOverride(c) + " | " + c.javaSrcSubOverride(c))
    println(c.wider(c))
    var susOut = ""
    val fn: suspend () -> Unit = { susOut = c.susCalls(c) }
    fn.startCoroutine(object : Continuation<Unit> {
        override val context = EmptyCoroutineContext
        override fun resumeWith(result: Result<Unit>) {}
    })
    println(susOut)
}
