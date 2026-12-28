// CASE: named in backticks
// NAMES:
// OTHER COLUMNS: Main.kt:2:5 Main.kt:3:5
fun f() {
    val `_` = 1
    val `_` = 2
}
// CASE: can be val destructuring
// NAMES: -Wextra -XXLanguage:+NameBasedDestructuring
// ONLY JETBRAINS: Main.kt:13:14: warning: VARIABLE_INITIALIZER_IS_REDUNDANT
// ONLY JETBRAINS: Main.kt:8:10: warning: VARIABLE_INITIALIZER_IS_REDUNDANT
fun f() {
    var (v1, v2) = Pair(1, "")
    print(v1); print(v2)
    var (v3, v4) = Pair(1, "")
    print(v3); print(v4)
    v4 = ""
    print(v4)
    var (v5, v6) = Pair(1, "")
    v5 = 2
    print(v5); print(v6)
    var [v7, v8] = Pair(1, "")
    print(v7); print(v8)
    var [v9, v10] = Pair(1, "")
    v10 = ""
    print(v9); print(v10)
}
// CASE: not-null assertion
// NAMES:
fun f(s: String, n: String?) {
    s!!.length
    n!!.length
}
// CASE: safe call
// NAMES:
// OTHER COLUMNS: Main.kt:2:8
fun f(s: String, n: String?) {
    s?.length
    n?.length
}
// CASE: senseless comparison
// NAMES:
fun f(s: String, n: String?): Boolean {
    if (s == null) return false
    if (null !== s) return true
    return n != null
}
// CASE: useless elvis
// NAMES:
fun f(s: String, n: String?) = (s ?: "") + (n ?: "")
// CASE: elvis nothing
// NAMES:
fun f(): String = TODO() ?: ""
fun g(s: String?) = run { s } ?: ""
// CASE: experimental
// NAMES: -Xuse-fir-experimental-checkers
// ONLY OURS: Main.kt:11:13: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:2:13: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:3:13: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:4:13: warning: REDUNDANT_INTERPOLATION_PREFIX
// ONLY OURS: Main.kt:9:13: warning: REDUNDANT_INTERPOLATION_PREFIX
fun f(x: Int) {
    println($$"plain")
    println($"x")
    println($"x$x")
    println($$"$$x")
    println($$"a$b")
    println($$"a${'$'}")
    println($$"a$`b`")
    println($$"$%")
    println("$%")
    println($$"""
        raw
    """)
}
// CASE: experimental warnings without the option
// NAMES:
fun f(x: Int) {
    println($$"plain")
    println($"x")
    println($"x$x")
    println($$"$$x")
    println($$"a$b")
    println($$"a${'$'}")
    println($$"a$`b`")
    println($$"$%")
    println("$%")
    println($$"""
        raw
    """)
}
