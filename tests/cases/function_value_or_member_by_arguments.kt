// A member comes before a function value of its name that takes the receiver, but only if it can be called with the
// arguments. Their types may need a smart cast by the receiver or the parameter's type, and a member may be hidden.
class OfText(val n: Int) { fun block(a: String) = "member $a" }
fun asserted(x: OfText?, block: OfText.(Int) -> String) = x!!.block(x.n)
fun safe(x: OfText?, block: OfText.(Int) -> String) = x?.block(x.n)
fun nested(xs: List<OfText>, block: OfText.(Int) -> String) = xs[0].block(xs[0].block(1))
fun nestedLambda(xs: List<OfText>, block: OfText.(String) -> String) = xs[0].block(run { "a".let { it + it } })
fun ofLambda(xs: List<OfText>, block: OfText.(Int) -> String) = xs.map { it }.first().let { it }.block(run { 1.let { it + it } })

class PropertyOfText(val block: (String) -> String)
class PrivateProperty(private val block: () -> String) { fun seen() = block() }
class NullableProperty(val block: (() -> String)?)
class Property(val block: (Int) -> String)
fun otherProperty(xs: List<PropertyOfText>, block: PropertyOfText.(Int) -> String) = xs[0].block(1 + 2)
fun privateProperty(xs: List<PrivateProperty>, block: PrivateProperty.() -> String) = xs[0].block()
fun nullableProperty(xs: List<NullableProperty>, block: NullableProperty.() -> String) = xs[0].block()
fun property(xs: List<Property>, block: Property.(Int) -> String) = xs[0].block(1 + 2)

class Box<T>(val v: T? = null) { fun get(): T = v!! }
class TakesList { fun block(a: TakesList, b: List<Int>) = "member" }
class TakesInt { fun block(a: Int) = "member $a" }
fun <T> none(): T? = null
fun inferred(xs: List<OfText>, block: OfText.(Box<Int>) -> String) = xs[0].block(Box())
fun inferredImplicit(block: TakesList.(List<Int>) -> String) = with(TakesList()) { block(this, emptyList()) }
fun inferredNull(xs: List<TakesInt>, block: TakesInt.(String?) -> String) = xs[0].block(none())

class Halver { fun half(i: Int) = i / 2 }
fun make() = Halver()
fun half(i: Int) = i / 2
fun <T> id(x: T): T = x
class OfFunction { fun block(f: (String) -> Int) = "member" }
class TakesFunction { fun block(a: TakesFunction, f: (Int) -> Int) = "member" }
class TakesBoxed { fun block(a: TakesBoxed, f: (Box<Int>) -> Int) = "member" }
class TakesSuspend { fun block(a: TakesSuspend, f: suspend (Int) -> Int) = "member" }
fun reference(xs: List<OfFunction>, block: OfFunction.((Int) -> Int) -> String) = xs[0].block(make()::half)
fun genericReference(xs: List<OfFunction>, block: OfFunction.((Box<Int>) -> Int) -> String) = xs[0].block(Box<Int>::get)
fun referenceImplicit(block: TakesFunction.((Int) -> Int) -> String) = with(TakesFunction()) { block(this, make()::half) }
fun genericImplicit(block: TakesFunction.((Int) -> Int) -> String) = with(TakesFunction()) { block(this, ::id) }
fun ofGenericClass(block: TakesBoxed.((Box<Int>) -> Int) -> String) = with(TakesBoxed()) { block(this, Box<Int>::get) }
fun suspending(block: TakesSuspend.(suspend (Int) -> Int) -> String) = with(TakesSuspend()) { block(this, ::half) }

fun shift(xs: List<Int>, shl: Int.(Long) -> String) = xs[0].shl(1L)
fun mask(xs: List<Int>, and: Int.(Long) -> String) = xs[0].and(1L)
fun add(xs: List<Int>, plus: Int.(Char) -> String) = xs[0].plus('a')
fun at(xs: List<String>, get: String.(Long) -> String) = xs[0].get(1L)
fun lambdaOfOperator(xs: List<Int>, plus: Int.(() -> Int) -> String) = xs[0].plus { 1 }
fun builtins(xs: List<Int>, plus: Int.(Int) -> String, and: Int.(Int) -> String) = "${xs[0].plus(1)} ${xs[0].and(1)}"

class ReturnsNothing { fun run() {} }
class TakesUnit { fun block(a: TakesUnit, u: Unit?) = "member $u" }
class OfUnit { fun block(u: Unit) = "member" }
fun unitImplicit(b: ReturnsNothing?, block: TakesUnit.(Unit) -> String) = with(TakesUnit()) { block(this, b?.run()) }
fun unit(xs: List<OfUnit>, b: ReturnsNothing?, block: OfUnit.(Unit?) -> String) = xs[0].block(b?.run())

class TakesExtension { fun block(a: TakesExtension, f: Int.() -> Int) = "member ${1.f()}" }
class TakesUnitFunction { fun block(a: TakesUnitFunction, f: (Int) -> Unit) = "member unit" }
class TakesInContext { fun block(a: TakesInContext, f: context(String) () -> Int) = "member context" }
fun extension(block: TakesExtension.(() -> Int) -> String) = with(TakesExtension()) { block(this, fun Int.() = 1) }
fun unitFunction(block: TakesUnitFunction.((Int) -> Int) -> String) = with(TakesUnitFunction()) { block(this, fun(i: Int) { }) }
fun inContext(block: TakesInContext.(() -> Int) -> String) = with(TakesInContext()) { block(this, context(s: String) fun() = s.length) }

class HiddenMember { @Deprecated("hidden", level = DeprecationLevel.HIDDEN) fun block() = "member" }
fun interface OfString { fun apply(s: String): Int }
class TakesInterface { fun block(f: OfString) = "member ${f.apply("abc")}" }
class Generic<T>(val v: T) { fun block(a: T) = "member $a" }
fun hidden(xs: List<HiddenMember>, block: HiddenMember.() -> String) = xs[0].block()
fun converted(xs: List<TakesInterface>, block: TakesInterface.((Int) -> Int) -> String) = xs[0].block { i: Int -> i + 1 }
fun <U> ofParameter(xs: List<Generic<U>>, block: Generic<U>.(Int) -> String) = xs[0].block(1)
class NoParameter { fun block(f: () -> Int) = "member" }
fun openLambda(xs: List<NoParameter>, block: NoParameter.((Int) -> Int) -> String) = xs[0].block { 1 }

fun main() {
    println("${asserted(OfText(1)) { "value $it" }} ${safe(OfText(2)) { "value $it" }} ${nested(listOf(OfText(3))) { "value $it" }}")
    println("${nestedLambda(listOf(OfText(1))) { "value $it" }} ${ofLambda(listOf(OfText(1))) { "value $it" }}")
    println("${otherProperty(listOf(PropertyOfText { "member" })) { "value" }} ${privateProperty(listOf(PrivateProperty { "member" })) { "value" }}")
    println("${nullableProperty(listOf(NullableProperty { "member" })) { "value" }} ${property(listOf(Property { "member" })) { "value" }}")
    println("${inferred(listOf(OfText(1))) { "value" }} ${inferredImplicit { "value" }} ${inferredNull(listOf(TakesInt())) { "value" }}")
    println("${reference(listOf(OfFunction())) { "value ${it(4)}" }} ${genericReference(listOf(OfFunction())) { "value" }}")
    println("${referenceImplicit { "value ${it(6)}" }} ${genericImplicit { "value ${it(6)}" }} ${ofGenericClass { "value" }} ${suspending { "value" }}")
    println("${shift(listOf(1)) { "value" }} ${mask(listOf(1)) { "value" }} ${add(listOf(1)) { "value" }} ${at(listOf("a")) { "value" }}")
    println("${lambdaOfOperator(listOf(1)) { "value" }} ${builtins(listOf(1), { "value" }, { "value" })}")
    println("${unitImplicit(null) { "value" }} ${unit(listOf(OfUnit()), null) { "value" }}")
    println("${extension { "value" }} ${unitFunction { "value" }} ${inContext { "value" }}")
    println("${hidden(listOf(HiddenMember())) { "value" }} ${converted(listOf(TakesInterface())) { "value" }}")
    println("${ofParameter(listOf(Generic("a"))) { "value" }} ${openLambda(listOf(NoParameter())) { "value" }}")
}
