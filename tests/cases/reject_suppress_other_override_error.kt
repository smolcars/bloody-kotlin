// REJECT: type of 'x' doesn't match the type of the overridden var-property
// The error of a var is VAR_TYPE_MISMATCH_ON_OVERRIDE, also over a val.
open class S { open val x: String = "x" }
class D : S() { @Suppress("PROPERTY_TYPE_MISMATCH_ON_OVERRIDE") override var x: String? = null }

fun main() {}
