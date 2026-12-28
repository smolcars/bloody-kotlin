// Checking an argument once for each of the calls around it takes no time here, and doubling the work with each level takes forever.
// CASE: a.f(1)
// NAMES:
class A { fun f(a: Int) = a }
fun test(a: A, f: A.(String) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(1))))))))))))))))))))))))))))))))))))))))
// CASE: a.f("")
// NAMES:
class A { fun f(a: Int) = a }
fun test(a: A, f: A.(String) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(""))))))))))))))))))))))))))))))))))))))))
// CASE: a.f(1L)
// NAMES:
// ONLY OURS: Main.kt:3:200: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:3:198: NONE_APPLICABLE
class A { fun f(a: Int) = a }
fun test(a: A, f: A.(String) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(1L))))))))))))))))))))))))))))))))))))))))
// CASE: a.f(1), a value that fits
// NAMES:
class A {
    fun f(a: String) = 1
    fun g(a: String, b: () -> Int) = 1
}
fun test(a: A, f: A.(Int) -> Int, g: A.(Int, () -> Int) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(1))))))))))))))))))))))))))))))))))))))))
// CASE: a.g(1) { 1 }, a value that fits
// NAMES:
class A {
    fun f(a: String) = 1
    fun g(a: String, b: () -> Int) = 1
}
fun test(a: A, f: A.(Int) -> Int, g: A.(Int, () -> Int) -> Int) = a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(a.g(1) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }
// CASE: a.f(a.g(1)), a member and a value by turns
// NAMES:
class A {
    fun f(a: String) = 1
    fun g(a: Int) = a
}
fun test(a: A, f: A.(Int) -> Int, g: A.(String) -> Int) = a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(1))))))))))))))))))))))))))))))))))))))))
// CASE: a.f(a.g(1L)), a member and a value by turns
// NAMES:
// ONLY OURS: Main.kt:6:103: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:111: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:119: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:127: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:135: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:143: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:151: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:159: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:167: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:175: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:183: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:191: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:199: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:207: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:217: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:219: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:63: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:71: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:79: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:87: ARGUMENT_TYPE_MISMATCH
// ONLY OURS: Main.kt:6:95: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:6:217: NONE_APPLICABLE
class A {
    fun f(a: String) = 1
    fun g(a: Int) = a
}
fun test(a: A, f: A.(Int) -> Int, g: A.(String) -> Int) = a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(a.f(a.g(1L))))))))))))))))))))))))))))))))))))))))
// CASE: a.f(1) { 1 }, and a value with a lambda
// NAMES:
class A { fun f(a: Int, b: () -> Int) = a }
fun test(a: A, f: A.(String, () -> Int) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(1) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }
// CASE: a.f(1L) { 1 }, and a value with a lambda
// NAMES:
// ONLY OURS: Main.kt:3:211: ARGUMENT_TYPE_MISMATCH
// ONLY JETBRAINS: Main.kt:3:209: NONE_APPLICABLE
class A { fun f(a: Int, b: () -> Int) = a }
fun test(a: A, f: A.(String, () -> Int) -> Int) = a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(a.f(1L) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }) { 1 }
// CASE: f(a, 1), a member of the receiver
// NAMES:
class A { fun f(a: A, b: String) = 1 }
fun A.test(a: A, f: A.(Int) -> Int) = f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, f(a, 1))))))))))))))))))))))))))))))))))))))))
