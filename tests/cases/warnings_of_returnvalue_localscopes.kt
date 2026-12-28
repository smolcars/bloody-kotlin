@file:MustUseReturnValues

fun localFun() {
    fun local(): Int = 123
    @IgnorableReturnValue fun localIgnorable() = ""
    local() // full:RETURN_VALUE_NOT_USED
    localIgnorable()
}

class Outer {
    fun foo(): String {
        class Inner {
            @IgnorableReturnValue fun bar() {
                fun local() = ""
                local() // full:RETURN_VALUE_NOT_USED
            }
            fun inner() = ""
        }
        Inner() // full:RETURN_VALUE_NOT_USED
        Inner().inner() // full:RETURN_VALUE_NOT_USED
        Inner().bar()
        return ""
    }

    fun bar(): String = ""
}

fun main() {
    Outer().foo() // RETURN_VALUE_NOT_USED
    Outer().bar() // RETURN_VALUE_NOT_USED
}
// CASE: with -Xreturn-value-checker=check
// NAMES: -Xreturn-value-checker=check
// CASE: with -Xreturn-value-checker=disable
// NAMES: -Xreturn-value-checker=disable
// CASE: with -Xreturn-value-checker=full
// NAMES: -Xreturn-value-checker=full
