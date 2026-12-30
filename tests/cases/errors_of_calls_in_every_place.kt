// CASE: a wrong call in every place
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY JETBRAINS: Main.kt:40:60: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:41:63: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:47:68: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:48:77: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:49:77: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:40:23: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:41:23: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:41:26: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:47:31: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:48:41: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:49:41: CANNOT_INFER_PARAMETER_TYPE
class P
class Q
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> ret(f: (T) -> Unit, g: () -> T): T = g()
fun <T> int(f: (T) -> Unit, g: () -> T): Int = 1
fun <T> id(x: T): T = x
fun <T> run1(f: () -> T): T = f()
fun unit(f: () -> Unit) { f() }
fun over(x: Int) {}
fun over(x: String) {}
fun f01(c: Boolean) { if (c) same({ x: P -> println(x) }, { Q() }) }
fun f02(c: Boolean) { if (c) same({ x: P -> println(x) }, { Q() }) else println() }
fun f03(c: Boolean) { when { c -> same({ x: P -> println(x) }, { Q() }) } }
fun f04(c: Boolean) { when { c -> same({ x: P -> println(x) }, { Q() }); else -> {} } }
fun f05(c: Boolean) { try { same({ x: P -> println(x) }, { Q() }) } catch (e: Exception) { } }
fun f06(c: Boolean) { while (c) same({ x: P -> println(x) }, { Q() }) }
fun f07(c: Boolean) { for (i in 1..2) { same({ x: P -> println(x) }, { Q() }) } }
fun f08(c: Boolean) = run { same({ x: P -> println(x) }, { Q() }) }
fun f09(c: Boolean) { run { same({ x: P -> println(x) }, { Q() }) } }
fun f10(c: Boolean) { unit { same({ x: P -> println(x) }, { Q() }) } }
fun f11(c: Boolean) { listOf(1).forEach { same({ x: P -> println(x) }, { Q() }) } }
fun f12(c: Boolean) { listOf(1).map { int({ x: P -> println(x) }, { Q() }) } }
fun f13(c: Boolean) { val y = if (c) int({ x: P -> println(x) }, { Q() }) else 1 }
fun f14(c: Boolean) { val y = if (id(c)) int({ x: P -> println(x) }, { Q() }) else id(1) }
fun f15(c: Boolean) { val y = id(int({ x: P -> println(x) }, { Q() })) }
fun f16(c: Boolean) { println(int({ x: P -> println(x) }, { Q() })) }
fun f17(c: Boolean) { over(int({ x: P -> println(x) }, { Q() })) }
fun f18(c: Boolean) { val y = 1 + int({ x: P -> println(x) }, { Q() }) }
fun f19(c: Boolean) { val y = "${int({ x: P -> println(x) }, { Q() })}" }
fun f21(c: Boolean) { val s: String? = null; s?.let { same({ x: P -> println(x) }, { Q() }) } }
fun f22(c: Boolean) { val s: String? = null; s ?: same({ x: P -> println(x) }, { Q() }) }
fun f23(c: Boolean) { val y by lazy { int({ x: P -> println(x) }, { Q() }) }; println(y) }
fun f24(c: Boolean) = same({ x: P -> println(x) }, { Q() })
fun f25(c: Boolean): Any = if (c) same({ x: P -> println(x) }, { Q() }) else 1
fun f27(c: Boolean) { buildList<Int> { same({ x: P -> println(x) }, { Q() }); add(1) } }
fun f28(c: Boolean) { with("") { same({ x: P -> println(x) }, { Q() }) } }
fun f29(c: Boolean) { "".apply { same({ x: P -> println(x) }, { Q() }) } }
fun f30(c: Boolean) { val f = { same({ x: P -> println(x) }, { Q() }) } }
fun f31(c: Boolean) { val f: () -> Unit = { same({ x: P -> println(x) }, { Q() }) } }
fun f32(c: Boolean) { run1 { ret({ x: P -> println(x) }, { Q() }) } }
fun f33(c: Boolean) { id(run1 { ret({ x: P -> println(x) }, { Q() }) }) }
fun f34(c: Boolean) { val y = if (c) ret({ x: P -> println(x) }, { Q() }) else null }
fun f35(c: Boolean) { val y = ret({ x: P -> println(x) }, { Q() }).toString() }
fun f36(c: Boolean) { val y: Any = ret({ x: P -> println(x) }, { Q() }) }
fun f37(c: Boolean) { val y = ret({ x: P -> println(x) }, { Q() }) as Any }
fun f38(c: Boolean) { ret({ x: P -> println(x) }, { Q() }) == null }
fun f39(c: Boolean) { val y = listOf(ret({ x: P -> println(x) }, { Q() })) }
fun f40(c: Boolean) { val y = listOf(1).map { ret({ x: P -> println(x) }, { Q() }) } }
fun f41(c: Boolean) { val y = listOf(1).map { ret({ x: P -> println(x) }, { Q() }) }.size }
fun f42(a: Any) { if (a is Q) { same({ x: P -> println(x) }, { a }) } }
fun f43(a: Any) { if (a !is Q) return; same({ x: P -> println(x) }, { a }) }
fun f44(a: Any) { a as Q; ret({ x: P -> println(x) }, { a }) }
fun f45(c: Boolean) { run { run { same({ x: P -> println(x) }, { Q() }) } } }
fun f46(c: Boolean) { val r = Runnable { same({ x: P -> println(x) }, { Q() }) } }
fun f47(c: Boolean) { Thread { same({ x: P -> println(x) }, { Q() }) } }
fun f48(c: Boolean) { run(fun() { same({ x: P -> println(x) }, { Q() }) }) }
fun f49(c: Boolean) { run(fun() = same({ x: P -> println(x) }, { Q() })) }
class C { val a = same({ x: P -> println(x) }, { Q() }); init { same({ x: P -> println(x) }, { Q() }) } }
class D(val a: Int = int({ x: P -> println(x) }, { Q() }))
fun f50(c: Boolean) { fun g() = same({ x: P -> println(x) }, { Q() }) }
fun f51(c: Boolean) { val o = object { fun g() { same({ x: P -> println(x) }, { Q() }) } } }
// CASE: a wrong call in a branch
// NAMES:
// ONLY OURS: Main.kt:11:25: RETURN_TYPE_MISMATCH
class P; class Q
fun <T> same(f: (T) -> Unit, g: () -> T) { f(g()) }
fun <T> ret(f: (T) -> Unit, g: () -> T): T = g()
fun <T> cell(b: List<T>, f: (T) -> Unit) { f(b[0]) }
fun h1(c: Boolean) { if (c) { println(); same({ x: P -> println(x) }, { Q() }) } }
fun h2(c: Boolean) { if (c) { same({ x: P -> println(x) }, { Q() }); println() } }
fun h3() { run { println(); same({ x: P -> println(x) }, { Q() }) } }
fun h4() { run { same({ x: P -> println(x) }, { Q() }); println() } }
fun h5(l: List<String>, c: Boolean) { if (c) cell(l) { x: Int -> println(x) } }
fun h6(c: Boolean) { val v: P? = if (c) ret({ x: P -> println(x) }, { Q() }) else null }
fun h7(c: Boolean): P = if (c) ret({ x: P -> println(x) }, { Q() }) else P()
fun h8(c: Boolean): P { return if (c) ret({ x -> println(x) }, { Q() }) else P() }
fun h9(c: Boolean) = if (c) ret({ x: P -> println(x) }, { Q() }) else P()
fun h10(c: Boolean) { val v = if (c) ret({ x: P -> println(x) }, { Q() }) else ret({ x: P -> println(x) }, { P() }) }
