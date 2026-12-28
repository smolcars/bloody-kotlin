// CASE: refused
// OPTIONS: -Xrender-internal-diagnostic-names
// REJECT: [FORBIDDEN_VARARG_PARAMETER_TYPE]
// REJECT: [INLINE_CLASS_CONSTRUCTOR_WRONG_PARAMETERS_SIZE]
// REJECT: [ABSENCE_OF_PRIMARY_CONSTRUCTOR_FOR_VALUE_CLASS]
// REJECT: [VALUE_CLASS_NOT_FINAL]
// REJECT: [WRONG_MODIFIER_TARGET]
// REJECT: [JVM_INLINE_WITHOUT_VALUE_CLASS]
// REJECT: [VALUE_CLASS_WITHOUT_JVM_INLINE_ANNOTATION]
inline value class A(val x: Int)
value inline class B(val x: String)
inline value class C(val x: Int, val y: String)
abstract inline value class D
inline value object E
@JvmInline inline value class New(val x: Int)
@JvmInline inline class Old(val x: Int)
value class NoAnnotation(val x: Int)
fun f(vararg xs: A) {}
fun g(vararg xs: B) {}
// CASE: deprecated
// MESSAGES: -Xrender-internal-diagnostic-names
inline class Old(val x: Int)
inline value class A(val x: Int)
value inline class B(val x: Int)
@JvmInline inline value class C(val x: Int)
