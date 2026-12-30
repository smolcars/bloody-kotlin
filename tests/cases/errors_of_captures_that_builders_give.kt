// CASE: the values of builders for a captured type
// NAMES:
// ONLY OURS: Main.kt:42:55: warning: UNNECESSARY_NOT_NULL_ASSERTION
// ONLY JETBRAINS: Main.kt:13:53: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:43: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:47: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:51: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:51: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:40: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:37:58: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:38:60: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:39:63: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:42:51: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:46:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:49:46: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:45: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:32: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:31: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:34: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:51: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:28:56: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:37:44: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:39:40: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:42:40: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:46:65: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:47:52: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:49:58: RETURN_TYPE_MISMATCH
class Bx<T>(var v: T) { fun put(x: T) { v = x }; fun get(): T = v }
class Bd<T> { var l: T? = null; fun yield(x: T) { l = x }; fun mat(): T = l as T }
class S<T>(val v: T, val box: Bx<T>, val ls: Bx<List<T>>)
fun <T> mk(b: Bd<T>.() -> Unit): T = Bd<T>().apply(b).mat()
fun <T> give(b: Bx<T>, f: () -> T) { b.put(f()) }
fun <T> give1(b: Bx<T>, f: (T) -> T) { b.put(f(b.get())) }
fun <T> giveV(b: Bx<T>, x: T) { b.put(x) }
fun <T> id(x: T): T = x
fun <T> same(a: T, b: T): T = b
fun <T> elv(a: T?): T? = a
fun c1(s: S<*>) { give(s.box) { mk { yield(1) } } }
fun c2(s: S<out Number>) { give(s.box) { mk { yield(1) } } }
fun c3(s: S<out Number>) { give(s.box) { mk { yield("a") } } }
fun c4(s: S<*>) { giveV(s.box, mk { yield(1) }) }
fun c5(s: S<*>) { give(s.ls) { buildList { add(1) } } }
fun c6(s: S<*>) { giveV(s.ls, buildList { add(1) }) }
fun c7(s: S<*>, c: Boolean) { give(s.box) { if (c) s.v else mk { yield(1) } } }
fun c8(s: S<*>, c: Boolean) { give(s.box) { if (c) mk { yield(1) } else s.v } }
fun c9(s: S<*>) { give(s.box) { id(mk { yield(1) }) } }
fun c10(s: S<*>) { give(s.box) { run { mk { yield(1) } } } }
fun c11(s: S<*>) { give1(s.box) { mk { yield(1) } } }
fun c12(s: S<*>) { give1(s.box) { x -> mk { yield(x); yield(1) } } }
fun c13(s: Bx<*>) { give(s) { mk { yield(1) } } }
fun c14(s: Bx<out Number>) { give(s) { mk { yield(1) } } }
fun c15(s: Bx<in Int>) { give(s) { mk { yield("a") } } }
fun c16(s: Bx<Int>) { give(s) { mk { yield("a") } } }
fun c17(s: Bx<Int>) { give(s) { mk { yield(null) } } }
fun c18(s: Bx<out Number>) { give(s) { same(mk { yield(1) }, 2) } }
fun c19(s: Bx<out Number>) { give(s) { mk<Number> { yield(1) } } }
fun c20(s: Bx<out Number>) { give(s) { mk { yield(1 as Number) } } }
fun c21(s: Bx<out Number>) { give(s) { mk { mk { yield(1) }; yield(1) } } }
fun c22(s: Bx<out Number>) { give(s) { mk { yield(mk { yield(1) }) } } }
fun c23(s: Bx<out Number>) { mk { give(s) { mk { yield(1) } }; yield(1) } }
fun c24(s: Bx<out Number>) { mk { give(s) { 1 }; yield(1) } }
fun c25(s: Bx<out Number>) { mk { yield(1); give(s) { mat() } } }
fun c26(s: Bx<out Number>) { mk { yield(1); giveV(s, mat()) } }
fun c27(s: Bx<out Number>) { mk { giveV(s, mat()); yield(1) } }
fun c28(s: Bx<out Number>) { mk { give(s) { mat() }; yield(1) } }
fun c29(s: Bx<out Number>) { give(s) { return@give mk { yield(1) } } }
fun c30(s: Bx<out Number>) { give(s, { mk { yield(1) } }) }
fun c31(s: Bx<out Number>) { give(s) { try { mk { yield(1) } } finally {} } }
fun c32(s: Bx<out Number>) { give(s) { mk { yield(1) }!! } }
fun c33(s: Bx<out Number>) { give(s) { val q = mk { yield(1) }; q } }
fun c34(s: Bx<out Number>) { give(s) { buildList { add(1) }.first() } }
fun c35(s: Bx<out Number>) { give(s) { (mk { yield(1) }) } }
fun c36(s: Bx<out Number>, n: Int?) { give(s) { n ?: mk { yield(1) } } }
fun c37(s: Bx<out Number>, n: Bd<Int>) { give(s) { n.run { mk { yield(1) } } } }
fun c38(s: Bx<out Number>) { give(s, fun() = mk { yield(1) }) }
fun c39(s: Bx<out List<Number>>) { give(s) { buildList { add(1) } } }
fun c40(s: Bx<Bx<out Number>>) { give(s.v) { mk { yield(1) } } }
fun c41(l: List<Bx<out Number>>) { l.forEach { give(it) { mk { yield(1) } } } }
fun c42(s: Bx<out Number>) { with(s) { give(this) { mk { yield(1) } } } }
// CASE: builders for the values of a captured type
// NAMES:
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// ONLY JETBRAINS: Main.kt:13:45: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:64: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:61: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:28:51: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:45: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:16:31: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:21:76: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:73: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:28:40: MEMBER_PROJECTED_OUT
class Bx<T>(var v: T) { fun put(x: T) { v = x } }
class Bd<T> { var l: T? = null; fun yield(x: T) { l = x } }
fun <T> mk(b: Bd<T>.() -> Unit): T { val d = Bd<T>(); d.b(); return d.l as T }
fun <T> mkI(b: (Bd<T>) -> Unit): T { val d = Bd<T>(); b(d); return d.l as T }
fun <T> give(b: Bx<T>, f: () -> T) { b.put(f()) }
fun <T> give2(b: Bx<T>, x: Int, f: (T) -> T) { b.put(f(b.v)) }
fun e1(s: Bx<*>) { give(s) { mkI { it.yield(1) } } }
fun e2(s: Bx<*>) { give(s) { mkI { d -> d.yield("a") } } }
fun e3(s: Bx<*>) { give(s) { mkI { d: Bd<Int> -> d.yield(1) } } }
fun e4(s: Bx<in String>) { give(s) { mk { yield(1) } } }
fun e5(s: Bx<in String>) { give(s) { mk { yield("a") } } }
fun e6(s: Bx<*>) { give(s) { mk { yield(s.v) } } }
fun e7(s: Bx<*>) { give2(s, 1) { mk { yield(it) } } }
fun e8(s: Bx<*>) { give(s) { mk { l = 1 } } }
fun e9(s: Bx<*>) { give(s) { mk { val q: Int? = l } } }
fun e10(s: Bx<*>) { give(s) { mk { foo() } } }
fun e11(s: Bx<*>) { give(s) { mk { } } }
fun e12(s: Bx<*>) { s.let { q -> give(q) { mk { yield(1) } } } }
fun e13(l: MutableMap<String, *>) { }
fun <K, V> putAll(m: MutableMap<K, V>, k: K, f: () -> V) { m[k] = f() }
fun e14(m: MutableMap<String, out List<*>>) { putAll(m, "a") { buildList { add(1) } } }
fun e15(m: MutableMap<String, out Any>) { m.getOrPut("a") { buildList { add(1) } } }
fun e16(m: MutableMap<String, out Any>) { m.getOrPut("a") { mk { yield(1) } } }
fun e17(m: MutableMap<String, *>) { m.getOrPut("a") { mk { yield(1) } } }
fun e18(m: MutableMap<String, *>) { m.getOrPut("a") { 1 } }
fun e19(m: MutableList<*>) { m.replaceAll { mk { yield(1) } } }
fun e20(m: MutableList<out Number>) { m.replaceAll { mk { yield(1) } } }
fun e21(m: Array<out Number>) { m.fill(mk { yield(1) }) }
// CASE: builders inside each other for a captured type
// NAMES:
// OTHER ORDER: ours prints all warnings before the errors, where kotlinc sorts both by place
// ONLY OURS: Main.kt:55:75: warning: RETURN_VALUE_NOT_USED_COERCION
// ONLY OURS: Main.kt:56:75: warning: RETURN_VALUE_NOT_USED_COERCION
// ONLY JETBRAINS: Main.kt:17:47: MEMBER_PROJECTED_OUT
// ONLY JETBRAINS: Main.kt:18:46: MEMBER_PROJECTED_OUT
// ONLY JETBRAINS: Main.kt:20:55: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:33:73: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:34:71: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:35:42: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:36:56: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:37:45: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:38:41: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:39:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:40:49: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:57:82: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:59:71: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:60:82: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:17:36: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:18:46: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:55: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:33:84: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:34:82: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:35:31: MEMBER_PROJECTED_OUT
// ONLY OURS: Main.kt:37:55: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:38:53: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:39:93: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:40:72: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:57:51: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:59:55: UNRESOLVED_REFERENCE_WRONG_RECEIVER
// ONLY OURS: Main.kt:60:66: UNRESOLVED_REFERENCE_WRONG_RECEIVER
class Bx<T>(var v: T) { fun put(x: T) { v = x } }
class Bd<T> { fun yield(x: T) {}; fun mat(): T = TODO(); fun fn(f: () -> T) {}; fun bx(b: Bx<T>) {} }
class S<T>(val v: T, val box: Bx<T>) { fun run4(f: () -> T): T = f(); fun <R> run3(f: (T) -> R): R = f(v) }
fun <T> S<T>.run2(f: () -> T): T = f()
fun <T> bld(b: Bd<T>.() -> Unit): Bd<T> = TODO()
fun <T> mk(b: Bd<T>.() -> Unit): T = TODO()
fun <T> give(b: Bx<T>, f: () -> T) {}
fun <T> give0(b: Bx<T>, f: () -> Unit) {}
fun <T, R> trans(b: Bx<T>, r: Bx<R>, f: (T) -> R) {}
fun <T : Comparable<T>> cmp(b: Bx<T>, f: () -> T) {}
fun <T> bdOf(b: Bx<T>, f: Bd<T>.() -> Unit) {}
fun <T> later(b: Bx<T>, f: () -> () -> T) {}
fun <T> mkL(b: (MutableList<T>) -> Unit): T = TODO()
fun <T> mkRes(b: Bd<T>.() -> T): T = TODO()
fun <A, B> mkP(b: Bd<A>.() -> B): B = TODO()
fun h1(s: Bx<*>) { bdOf(s) { yield(1) } }
fun h2(s: Bx<*>) { bdOf(s) { yield(mk { yield(1) }) } }
fun h3(s: Bx<*>) { bdOf(s) { fn { mk { yield(1) } } } }
fun h4(s: Bx<*>) { later(s) { { mk { yield(1) } } } }
fun h5(s: Bx<*>, r: Bx<*>) { trans(s, r) { mk { yield(it) } } }
fun h6(s: Bx<Int>, r: Bx<*>) { trans(s, r) { mk { yield(it) } } }
fun h7(s: Bx<Int>, r: Bx<out Number>) { trans(s, r) { x -> mk { yield(x) } } }
fun h8(s: Bx<*>) { give(s) { mkL { it.add(1) } } }
fun h9(s: Bx<*>) { give(s) { mkRes { 1 } } }
fun h10(s: Bx<*>) { give(s) { mkRes { yield(1); 1 } } }
fun h11(s: Bx<*>) { give(s) { mkP { yield(1); 1 } } }
fun h12(s: Bx<*>) { give(s) { mkP { yield(1); mat() } } }
fun h13(s: Bx<*>) { give(s) { mk { yield("a"); yield(s.v) } } }
fun h14(s: Bx<out Number>) { give(s) { mk { yield(s.v) } } }
fun h15(s: Bx<out Number>) { give(s) { mk { yield(s.v.toInt()) } } }
fun h16(m: MutableMap<String, *>) { m.getOrPut("a") { buildString { append(1) } } }
fun h17(m: MutableMap<String, out Number>) { m.getOrPut("a") { mk { yield(m.size) } } }
fun h18(m: MutableMap<String, out Collection<Int>>) { m.getOrPut("a") { buildSet { add(1) } } }
fun h19(m: MutableMap<String, out Sequence<Int>>) { m.getOrPut("a") { sequence { yield(1) } } }
fun h20(m: Array<*>) { m.fill(mk { yield(1) }) }
fun h21(m: MutableList<*>) { m.replaceAll { mk { yield(it) } } }
fun h22(m: MutableList<*>) { m.replaceAll { buildList { add(1) } } }
fun h23(m: Bx<out List<*>>) { give(m) { buildList { add(1) } } }
fun h24(m: Bx<out Any>, c: Boolean) { give(m) { if (c) buildList { add(1) } else buildSet { add(1) } } }
fun h25(m: Bx<out Any>, c: Boolean) { give(m) { when { c -> mk { yield(1) }; else -> m.v } } }
fun h26(m: Bx<*>) { m.let { give(it) { mk { yield(1) } } } }
fun h27(m: List<Bx<*>>) { for (b in m) give(b) { mk { yield(1) } } }
fun h28(m: Bx<*>) = give(m) { mk { yield(1) } }
fun h29(m: Bx<*>) { bld { give(m) { mk { yield(1) } }; yield(2) } }
fun h30(m: Bx<*>) { bld { yield(2); give(m) { mk { yield(1) } } } }
fun h31(m: Bx<*>) { bld { yield(2); give(m) { mat() } } }
fun h32(m: Bx<*>) { bld { yield(2); give(m) { 1 } } }
fun h33(m: Bx<*>) { bld { yield(2); give(m) { mk { yield(mat()) } } } }
fun h34(m: Bx<*>) { buildList { add(2); give(m) { first() } } }
fun h35(m: Bx<*>) { buildList { add(2); give(m) { this[0] } } }
fun h36(m: Bx<*>) { buildList { add(2); m.v = this[0] } }
fun h37(m: Bx<*>) { buildList { add(2); m.put(this[0]) } }
fun h38(m: MutableList<*>) { buildList { add(2); m.add(this[0]) } }
fun h39(m: MutableList<out Number>) { buildList { add(2); m.addAll(this) } }
fun h40(m: MutableMap<String, *>) { buildList { add(2); m.getOrPut("a") { first() } } }
fun h41(m: MutableMap<String, *>) { buildList { add(2); m.getOrPut("a") { this[0] } } }
fun h42(m: MutableMap<String, *>) { buildList { m.getOrPut("a") { this[0] }; add(2) } }
fun h43(m: MutableMap<String, *>) { buildList { m.getOrPut("a") { 1 }; add(2) } }
fun h44(m: MutableMap<String, *>) { buildList { add(m.getOrPut("a") { 1 }) } }
fun h45(m: MutableMap<String, *>) { buildList { add(2); addAll(m.getOrPut("a") { this }) } }
// CASE: builders in a lambda that takes a captured type
// NAMES:
// ONLY JETBRAINS: Main.kt:5:62: ASSIGNMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:64: ASSIGNMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:80: ASSIGNMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:5:62: TYPE_MISMATCH
// ONLY OURS: Main.kt:13:64: TYPE_MISMATCH
// ONLY OURS: Main.kt:15:37: CANNOT_INFER_PARAMETER_TYPE
// ONLY OURS: Main.kt:15:47: internal error: builder inference left the lambda's check unfinished (params)
// What a builder takes is no value of a captured type of a lambda around it.
class Box<T>(var v: T) { fun upd(f: (T) -> T) { v = f(v) } }
fun <T, R> both(b: Box<T>, f: (Box<T>) -> R): R = f(b)
fun <T, R> ext(b: Box<T>, f: Box<T>.() -> R): R = b.f()
fun g1(b: Box<*>) { both(b) { x -> buildList { add(1); x.v = first() } } }
fun g2(b: Box<*>) { both(b) { x -> buildList { add(1); x.upd { first() } } } }
fun g3(b: Box<*>) { both(b) { x -> buildList { add(1); x.upd { this[0] } } } }
fun g4(b: Box<*>) { both(b) { x -> buildList { add(1); forEach { y -> x.v = y } } } }
fun g5(b: Box<*>) { both(b) { x -> buildList { add(1); forEach { y -> x.upd { y } } } } }
fun g6(b: Box<*>) { both(b) { x -> buildMap { put(1, 1); x.upd { getValue(1) } } } }
fun g7(b: Box<*>) { ext(b) { buildList { add(1); upd { first() } } } }
fun g8(b: Box<*>, c: Box<*>) { both(b) { x -> both(c) { y -> buildList { add(y.v); x.upd { first() } } } } }
fun g9(b: Box<*>) { both(b) { x -> buildList { add(x.v); x.v = first() } } }
fun g10(b: Box<*>) { both(b) { x -> buildList { add(x.v); x.upd { first() } } } }
fun g11(b: Box<*>) { both(b) { x -> buildList { add(x.v); forEach { y -> x.v = y } } } }
fun g12(b: Box<*>) { both(b) { x -> buildList { add(1); x.v = x.v; x.upd { it } } } }
fun g13(b: Box<out Number>) { both(b) { x -> buildList { add(1); x.v = first() } } }
fun g14(b: Box<in Number>) { both(b) { x -> buildList { add(1); x.v = first() } } }
fun g15(b: Box<in Number>) { both(b) { x -> buildList { add("1"); x.v = first() } } }
fun g16(b: Box<in Number>) { both(b) { x -> buildList { add(1); x.upd { first() } } } }
fun g17(b: Box<*>) { both(b) { x -> buildList { add(1); val z = first(); x.v = z } } }
fun g18(b: Box<*>) { both(b) { x -> sequence { yield(1); x.upd { 1 } } } }
fun g19(b: Box<*>) { both(b) { x -> buildList { add(1); add(if (size > 1) 1 else x.v) } } }
// CASE: builders beside other values for a captured type
// NAMES:
// ONLY JETBRAINS: Main.kt:9:31: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:10:31: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:13:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:14:73: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:15:43: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:16:36: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:20:40: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:21:41: RETURN_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:22:55: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:9:42: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:10:42: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:13:61: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:15:61: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:31: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:47: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:16:52: RETURN_TYPE_MISMATCH
// ONLY OURS: Main.kt:20:51: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:21:52: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:22:66: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:14:59: warning: USELESS_ELVIS
// OTHER ORDER: ours reports errors in the order in which it finds them, and kotlinc sorts them by place
// The same for a builder beside another value.
class Box<T>(var v: T)
class Bd<T> { var l: T? = null; fun yield(x: T) { l = x } }
fun <T> mn(b: Bd<T>.() -> Unit): T? { val d = Bd<T>(); d.b(); return d.l }
fun <T> mk(b: Bd<T>.() -> Unit): T { val d = Bd<T>(); d.b(); return d.l!! }
fun <T> id(x: T): T = x
fun <T> nl(x: T): T? = x
fun <T> give(b: Box<T>, f: () -> T) { b.v = f() }
fun f1(b: Box<*>) { give(b) { mn { yield(1) } ?: 3 } }
fun f2(b: Box<*>) { give(b) { mn { yield(1) } ?: b.v } }
fun f3(b: Box<*>) { give(b) { nl(1) ?: 3 } }
fun f4(b: Box<*>) { give(b) { nl(1) ?: b.v } }
fun f5(b: Box<*>, c: Boolean) { give(b) { if (c) mn { yield(1) } else 3 } }
fun f6(b: Box<*>, c: Boolean) { give(b) { mk { yield(1) } ?: mk { yield(2) } } }
fun f7(b: Box<*>, c: Boolean) { give(b) { b.v ?: mk { yield(2) } } }
fun f8(b: Box<String>) { give(b) { mn { yield(1) } ?: 3 } }
fun f9(b: Box<String>) { give(b) { mn { yield("") } ?: "3" } }
fun f10(b: Box<String>) { give(b) { mn { yield(1) } ?: b.v } }
fun f11(b: Box<in String>) { give(b) { mn { yield("") } ?: "" } }
fun f12(b: Box<in String>) { give(b) { mn { yield(1) } ?: 1 } }
fun f13(b: Box<out String>) { give(b) { mn { yield("") } ?: "" } }
fun f14(m: MutableMap<String, *>) { m.getOrPut("a") { mn { yield(1) } ?: mn { yield(2) } } }
fun f15(b: Box<*>) { give(b) { b.v ?: b.v } }
