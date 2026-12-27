// MESSAGES: -Wextra
// An annotation covers the code under it, whichever check reports it.
package suppressed

fun nothing() {}

@Suppress("REDUNDANT_VISIBILITY_MODIFIER") public final class A(public val a: Int) { public final fun f(): Int = return 1 }
@Suppress("REDUNDANT_MODALITY_MODIFIER") public final class B(public val a: Int) { public final fun f(): Int = return 1 }
@Suppress("REDUNDANT_RETURN") public final class C(public val a: Int) { public final fun f(): Int = return 1 }
@Suppress("warnings") public final class D(public val a: Int) { public final fun f(): Int = return 1 }

fun code(xs: List<Int>) {
    @Suppress("REDUNDANT_RETURN") fun one(): Int = return 1
    fun two(): Int = return 2
    @Suppress("UNUSED_ANONYMOUS_PARAMETER") val a = xs.map { x -> 1 }
    val b = xs.map { x -> 1 }
    @Suppress("UNNAMED_PROPERTY_WITH_IMPLICIT_IGNORABLE_TYPE") val _ = nothing()
    val _ = nothing()
    @Suppress("REDUNDANT_VISIBILITY_MODIFIER") class Local(public val a: Int) { public fun f(): Int = return 1 }
    val o = @Suppress("REDUNDANT_RETURN") object { public fun f(): Int = return 1 }
    println(run { @Suppress("REDUNDANT_VISIBILITY_MODIFIER") object { public fun f(): Int = return 1 }.f() })
    println("${one() + two() + a.size + b.size + Local(1).f() + o.f()}")
}

class E {
    @Suppress("REDUNDANT_RETURN", "REDUNDANT_VISIBILITY_MODIFIER") public val a: Int get() = return 1
    public val b: Int @Suppress("REDUNDANT_RETURN") get() = return 1
}
