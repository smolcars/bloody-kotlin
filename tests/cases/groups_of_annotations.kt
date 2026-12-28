// CASE: complete
// NAMES:
annotation class A
annotation class B
@file:[A B]
@[A B]
class C(@param:[A B] val p: Int, @[A] @B val q: Int)
// CASE: parameter without a type
// NAMES:
// ONLY JETBRAINS: Main.kt:5:9: VALUE_PARAMETER_WITHOUT_EXPLICIT_TYPE
annotation class A
annotation class B
@file:[A B]
@[A B]
class C(@param:[A B] val p, @[A] @B val q: Int)
