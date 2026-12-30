// Calls of `f()` in inner classes beside outer functions, extension properties, smart-cast properties, nullable/generic/context invokes, and top-level invoke.
// CASE: inner class invoke via extension property, smart cast, nullable receiver, generic invoke, and context function
// FILE: Main.kt
class V
operator fun V?.invoke() = "V?.invoke"
class Gen { operator fun <T> invoke(x: T) = "Gen:$x" }
class Ctx
val Ctx.extF: () -> String get() = { "extF" }

class Outer {
    fun extF() = "Outer.extF"
    fun sc() = "Outer.sc"
    fun nv() = "Outer.nv"
    fun nvMember() = "Outer.nvMember"
    fun gen(x: Int) = "Outer.gen:$x"
    fun cf() = "Outer.cf"

    inner class In {
        val sc: Any = { "smartCast" }
        val nv: V? = null
        val nvMember: V? = null
        operator fun V?.invoke() = "memberV?.invoke"
        val gen = Gen()
        val cf: context(Int) () -> String = { "ctx:${implicit<Int>()}" }

        fun testExt(ctx: Ctx) = with(ctx) { extF() }
        fun testSmartCast() = if (sc is Function0<*>) sc().toString() else "no"
        fun testNullableMember() = nvMember()
        fun testGeneric() = gen(1)
        fun testContext() = with(7) { cf() }
    }
    inner class InTop {
        val nv: V? = null
        fun testNullableTop() = nv()
    }
}

context(x: T) fun <T> implicit(): T = x

fun main() {
    val inner = Outer().In()
    println(inner.testExt(Ctx()))
    println(inner.testSmartCast())
    println(inner.testNullableMember())
    println(Outer().InTop().testNullableTop())
    println(inner.testGeneric())
    println(inner.testContext())
}

// CASE: inner class of an inner class invokes outer function over top-level invoke on enclosing inner class property
// FILE: Main.kt
class P
operator fun P.invoke() = "P.invoke"

class Out {
    fun f() = "Out.f"
    inner class M {
        val f = P()
        fun inM() = f()
        inner class N {
            fun inN() = f()
        }
    }
}

fun main() {
    val m = Out().M()
    println(m.inM() + " " + m.N().inN())
}

// CASE: forward-declared property, member invoke with lambda, inapplicable outer generic, and inapplicable extension property
// FILE: Main.kt
class UseCase {
    operator fun invoke(g: () -> Unit): String {
        g()
        return "UC"
    }
}
class P2
operator fun P2.invoke(x: String) = "P2:$x"
class P3 {
    operator fun <T : Number> invoke(x: T) = "P3.mem:$x"
}
operator fun P3.invoke(x: String) = "P3.top:$x"
class Y
val Y.ey: (Int) -> String get() = { "Y:$it" }
val Y.ney: ((Int) -> String)? get() = null

class Host {
    fun fwd() = "Host.fwd"
    fun load(g: () -> Unit) = "Host.load"
    fun <T : Number> gen(x: T) = "Host.gen:$x"
    fun runArg(x: Int) = "Host.runArg:$x"
    fun p3(x: String) = "Host.p3:$x"
    fun ey(x: Any?) = "Host.ey:$x"
    fun ney(x: Any?) = "Host.ney:$x"

    fun directEy(y: Y) = y.run { ey(1) + " " + ey(listOf(1)) + " " + ney(1) }

    inner class Forward {
        fun test() = fwd()
        val fwd = { "Forward.fwd" }
    }
    inner class Direct {
        val load = UseCase()
        fun click() = load { }
    }
    inner class Vm {
        val load = UseCase()
        val gen = P2()
        val runArg = P2()
        val p3 = P3()
        inner class Row {
            fun click() = load { }
            fun callGen() = gen("hello")
            fun callRunArg() = runArg(run { "hello" })
            fun callP3Str() = p3("hello")
            fun callP3Int() = p3(7)
            fun deepEy(y: Y) = y.run { ey(1) + " " + ey(listOf(1)) + " " + ney(1) }
        }
    }
    inner class ExtUser {
        fun runInt(y: Y) = y.run { ey(1) }
        fun runList(y: Y) = y.run { ey(listOf(1)) }
        fun runNull(y: Y) = y.run { ney(1) }
    }
}

fun main() {
    val h = Host()
    println(h.directEy(Y()))
    println(h.Forward().test())
    println(h.Direct().click())
    println(h.Vm().Row().click())
    println(h.Vm().Row().callGen())
    println(h.Vm().Row().callRunArg())
    println(h.Vm().Row().callP3Str())
    println(h.Vm().Row().callP3Int())
    println(h.Vm().Row().deepEy(Y()))
    println(h.ExtUser().runInt(Y()))
    println(h.ExtUser().runList(Y()))
    println(h.ExtUser().runNull(Y()))
}

// CASE: Java SAM, Function<*>, and substituted lambda arity beside outer functions
// FILE: Main.kt
class PTop
operator fun PTop.invoke(x: () -> Unit) = "top"
class PFn { operator fun invoke(x: Function<*>) = "PFn" }
class RunnableUseCase { operator fun invoke(g: Runnable): String { g.run(); return "RUC" } }
class Action<T> { operator fun invoke(callback: T) = "action" }

class SamHost {
    fun loadRun(x: Runnable) = "outerRun"
    fun loadRunNull(x: Runnable?) = "outerRunNull"
    fun loadFn(x: Function<*>) = "outerFn"
    fun loadMemFn(x: () -> Unit) = "outerMemFn"
    fun loadDirect(x: () -> Unit) = "outerDirect"
    fun loadArity(x: () -> Unit) = "outerArity"

    inner class Mid {
        val loadRun = PTop()
        val loadRunNull = PTop()
        val loadFn = PTop()
        val loadMemFn = PFn()
        inner class In {
            fun a() = loadRun { }
            fun b() = loadRunNull { }
            fun c() = loadFn { }
            fun d() = loadMemFn { }
        }
    }
    inner class Direct {
        val loadDirect = RunnableUseCase()
        val loadArity = Action<(Int, Int) -> Unit>()
        fun a() = loadDirect { }
        fun b() = loadArity { }
    }
    inner class GenericDirect<T> {
        val loadArity = Action<T>()
        fun a() = loadArity { }
    }
}

class CompAction { operator fun invoke(c: Comparable<String>) = "comp" }
class CallAction { operator fun invoke(c: java.util.concurrent.Callable<Int>) = "callable" }
class FnIntAction { operator fun invoke(f: Function<Int>) = "fnInt" }
class KFnAction { operator fun invoke(x: kotlin.reflect.KFunction0<Int>) = "innerFn" }
class KFnUnitAction { operator fun invoke(x: kotlin.reflect.KFunction0<Unit>) = "innerUnit" }
class KPropAction { operator fun invoke(x: kotlin.reflect.KProperty0<Int>) = "innerProp" }
fun answer() = 42
fun byString(s: String): Int = s.length
val number = 7
class NestedGenericHost<T> {
    fun load(x: T) = "outerGen"
    inner class Mid {
        val load = PTop()
        inner class In { fun a() = load { } }
    }
}
class HostAnon {
    fun loadComp(x: () -> Int) = "outerComp"
    fun loadCompRef(x: (String) -> Int) = "outerCompRef"
    fun loadCall(x: () -> Unit) = "outerCall"
    fun loadCallStr(x: () -> String) = "outerCallStr"
    fun loadFnInt(x: () -> String) = "outerFnInt"
    fun foo(x: () -> Int) = "outerFn"
    fun fooUnit(x: () -> Int) = "outerUnit"
    fun bar(x: () -> Int) = "outerProp"
    inner class In {
        val loadComp = CompAction()
        val loadCompRef = CompAction()
        val loadCall = CallAction()
        val loadCallStr = CallAction()
        val loadFnInt = FnIntAction()
        val foo = KFnAction()
        val fooUnit = KFnUnitAction()
        val bar = KPropAction()
        fun a() = loadComp({ 1 })
        fun b() = loadCall(fun() {})
        fun c() = loadCallStr(fun(): String = "a")
        fun d() = loadFnInt(fun(): String = "a")
        fun e() = foo(::answer)
        fun f() = bar(::number)
        fun g() = loadCompRef(::byString)
        fun h() = fooUnit(::answer)
    }
}

fun main() {
    val h = SamHost()
    val nested = h.Mid().In()
    println(nested.a() + " " + nested.b() + " " + nested.c() + " " + nested.d())
    val d = h.Direct()
    println(d.a() + " " + d.b() + " " + h.GenericDirect<Int>().a())
    val ha = HostAnon().In()
    println(ha.a() + " " + ha.b() + " " + ha.c() + " " + ha.d() + " " + ha.e() + " " + ha.f() + " " + ha.g() + " " + ha.h())
    println(NestedGenericHost<Int>().Mid().In().a())
}
