// PLUGIN: compose
// OPTIONS: -Xrender-internal-diagnostic-names
// FILE: Lib.kt
package lib

import androidx.compose.runtime.Composable

@Composable fun Text(text: String) {}
@Composable inline fun Row(content: @Composable () -> Unit) = content()
@Composable inline fun <R> Measure(block: @Composable () -> R): R = block()
// FILE: Main.kt
// CASE: not composable
// REJECT: @Composable invocations
fun f() { lib.Text("t") }
// CASE: forbidden inline
// REJECT: [CAPTURED_COMPOSABLE_INVOCATION]
// REJECT: Composable calls are not allowed inside the f parameter of runNow
inline fun runNow(f: @androidx.compose.runtime.DisallowComposableCalls () -> Unit) = f()
@androidx.compose.runtime.Composable fun A() { runNow { lib.Text("t") } }
// CASE: plain lambda
// REJECT: @Composable invocations
@androidx.compose.runtime.Composable fun A() { val f = { lib.Text("t") } }
// CASE: suspend
// REJECT: cannot be annotated as suspend
@androidx.compose.runtime.Composable suspend fun A() {}
// CASE: backing field
// REJECT: not able to have backing fields
@get:androidx.compose.runtime.Composable val x = 1
// CASE: var
// REJECT: not able to have backing fields
var x: Int @androidx.compose.runtime.Composable get() = 1
 set(v) {}
// CASE: override mismatch
// REJECT: conflicting overloads
interface I { val x: Int @androidx.compose.runtime.Composable get }
class C : I { override val x: Int get() = 1 }
// CASE: try
// REJECT: try catch is not supported
@androidx.compose.runtime.Composable fun A() { try { lib.Text("t") } finally {} }
// CASE: property reference
// REJECT: property references are not currently supported
val x: Int @androidx.compose.runtime.Composable get() = 1
val r = ::x
// CASE: key without keys
// REJECT: key requires at least one argument
@androidx.compose.runtime.Composable fun A() { androidx.compose.runtime.key {} }
// CASE: key with only a block
// REJECT: key requires at least one argument
@androidx.compose.runtime.Composable fun A(c: @androidx.compose.runtime.Composable () -> Unit) { androidx.compose.runtime.key(block = c) }
// CASE: reference as a function type
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: KComposableFunction1<Int, Unit> but (Int) -> Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
val f: (Int) -> Unit = ::B
// CASE: reference as a KFunction
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: KComposableFunction1<Int, Unit> but KFunction1<Int, Unit>
@androidx.compose.runtime.Composable fun B(n: Int) {}
val f: kotlin.reflect.KFunction1<Int, Unit> = ::B
// CASE: reference argument
// REJECT: [INAPPLICABLE_CANDIDATE]
// REJECT: KComposableFunction1<Int, Unit> but (Int) -> Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun take(f: (Int) -> Unit) {}
fun g() = take(::B)
// CASE: KFunction argument
// REJECT: [INAPPLICABLE_CANDIDATE]
// REJECT: KComposableFunction1<Int, Unit>
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun take(f: kotlin.reflect.KFunction1<Int, Unit>) {}
fun g() = take(::B)
// CASE: returned reference
// REJECT: [RETURN_TYPE_MISMATCH]
// REJECT: KComposableFunction1<Int, Unit> but (Int) -> Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun r(): (Int) -> Unit = ::B
// CASE: bound reference
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: KComposableFunction1<String, Unit>
class H { @androidx.compose.runtime.Composable fun Line(s: String) {} }
val f: (String) -> Unit = H()::Line
// CASE: member reference
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: KComposableFunction2<H, String, Unit>
class H { @androidx.compose.runtime.Composable fun Line(s: String) {} }
val f: (H, String) -> Unit = H::Line
// CASE: suspend type
// REJECT: [AMBIGUOUS_FUNCTION_TYPE_KIND]
// REJECT: [suspend, @Composable]
fun f(g: @androidx.compose.runtime.Composable suspend () -> Unit) {}
// CASE: type check
// REJECT: [CANNOT_CHECK_FOR_ERASED]
// REJECT: erased type
fun f(x: Any) = x is @androidx.compose.runtime.Composable () -> Unit
// CASE: generic reference
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: List<@Composable (Int) -> Unit> but List<(Int) -> Unit>
@androidx.compose.runtime.Composable fun B(n: Int) {}
val l: List<(Int) -> Unit> = listOf(::B)
// CASE: generic reference argument
// REJECT: [ARGUMENT_TYPE_MISMATCH]
// REJECT: @Composable (Int) -> Unit but (Int) -> Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun <T> id(x: T) = x
fun take(f: (Int) -> Unit) {}
fun g() = take(id(::B))
// CASE: inferred function type
// REJECT: cannot infer type for type parameter 'T'
// REJECT: inapplicable candidate(s): fun B(n: Int): Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun <T> takeT(f: (T) -> Unit) {}
fun g() = takeT(::B)
// CASE: fun interface reference
// REJECT: [INAPPLICABLE_CANDIDATE]
// REJECT: inapplicable candidate(s): fun B(n: Int): Unit
@androidx.compose.runtime.Composable fun B(n: Int) {}
fun interface R { fun run(n: Int) }
fun takeR(r: R) {}
fun g() = takeR(::B)
// CASE: SAM lambda's super
// REJECT: [SUPER_NOT_AVAILABLE]
// REJECT: 'super' is not available
fun interface P { @androidx.compose.runtime.Composable fun p(x: Int): String }
val a: P = { k -> super.toString() }
// CASE: SAM lambda's toString
// REJECT: [UNRESOLVED_REFERENCE]
// REJECT: unresolved reference: toString
fun interface P { @androidx.compose.runtime.Composable fun p(x: Int): String }
val b: P = { k -> toString() }
// CASE: SAM lambda's method
// REJECT: [UNRESOLVED_REFERENCE]
// REJECT: unresolved reference: p
fun interface P { @androidx.compose.runtime.Composable fun p(x: Int): String }
val c: P = { k -> p(k) }
// CASE: SAM reference value
// REJECT: [INITIALIZER_TYPE_MISMATCH]
// REJECT: KComposableFunction1<Int, String> but P
fun interface P { @androidx.compose.runtime.Composable fun p(x: Int): String }
@androidx.compose.runtime.Composable fun Q(x: Int) = ""
val l: P = ::Q
// CASE: returned SAM reference
// REJECT: [RETURN_TYPE_MISMATCH]
// REJECT: KComposableFunction1<Int, String> but P
fun interface P { @androidx.compose.runtime.Composable fun p(x: Int): String }
@androidx.compose.runtime.Composable fun Q(x: Int) = ""
fun r(): P = ::Q
// CASE: wide lambda
// UNSUPPORTED: composable lambdas with more than 9 parameters are not supported
import androidx.compose.runtime.Composable

val f: @Composable (Int, Int, Int, Int, Int, Int, Int, Int, Int, Int) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> }
// CASE: only spread keys
// UNSUPPORTED: key() with only spread arrays of keys is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun A(ks: Array<Any>) { androidx.compose.runtime.key(*ks) {} }
// CASE: named keys
// UNSUPPORTED: key() with only spread arrays of keys is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun A(ks: Array<Any>) { androidx.compose.runtime.key(keys = ks) {} }
// CASE: variable block
// UNSUPPORTED: key() with a block other than a lambda is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun A(c: @Composable () -> Unit) { androidx.compose.runtime.key(1, block = c) }
// CASE: reference block
// UNSUPPORTED: key() with a block other than a lambda is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun B() {}
@Composable fun A() { androidx.compose.runtime.key(1, block = ::B) }
// CASE: implemented type
// UNSUPPORTED: classes that implement composable function types are not supported
import androidx.compose.runtime.Composable

abstract class C : @Composable () -> Unit
// CASE: unrelated SAM param
// UNSUPPORTED: lambdas converted to fun interfaces with composable functions that declare parameter types other than the function's or their supertypes are not supported
import androidx.compose.runtime.Composable

fun interface P { @Composable fun p(x: Pair<Int, Int>): Int }
val p: P = { x: String -> x.length }
// CASE: inferred SAM pair
// UNSUPPORTED: lambdas converted to fun interfaces with composable functions whose type arguments other arguments give otherwise are not supported
import androidx.compose.runtime.Composable

fun interface P<T> { @Composable fun p(): T }
fun <T> both(x: P<T>, y: P<T>) = x
val c = both({ 1 }, { "s" })
// CASE: non-local break
// UNSUPPORTED: a non-local break from the lambda of an inline composable is not supported: kotlinc's Compose plugin leaves its groups open
import androidx.compose.runtime.Composable

@Composable fun A() { for (i in 0..2) lib.Row { break } }
// CASE: return to forEach
// UNSUPPORTED: a return from the lambda of an inline composable to the lambda of 'forEach' is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun A() { listOf(1).forEach f@{ lib.Row { return@f } } }
// CASE: return to key
// UNSUPPORTED: a return from the lambda of an inline composable to the lambda of key() is not supported: kotlinc's Compose plugin fails to compile it
import androidx.compose.runtime.Composable

@Composable fun A() { androidx.compose.runtime.key(1) k@{ lib.Row { return@k } } }
// CASE: return to value lambda
// UNSUPPORTED: a return from the lambda of an inline composable to an inlined composable lambda that returns a value is not supported: kotlinc's Compose plugin leaves its groups unbalanced
import androidx.compose.runtime.Composable

@Composable fun A() { lib.Measure m@{ lib.Row { return@m 1 }; 2 } }
