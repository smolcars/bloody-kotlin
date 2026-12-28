// A program can suppress the error of an annotation that only common code can use. It has no effect.
@file:Suppress("OPTIONAL_DECLARATION_USAGE_IN_NON_COMMON_SOURCE")

import kotlin.js.JsName

@JsName("other") fun shown() = "shown"

fun main() {
    println(shown())
    println(Class.forName("MainKt").getDeclaredMethod("shown").annotations.size)
}
