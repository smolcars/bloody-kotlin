// A program can suppress the errors about annotations that only common code can use. They have no effect.
@file:Suppress("OPTIONAL_DECLARATION_USAGE_IN_NON_COMMON_SOURCE")
@file:OptIn(ExperimentalMultiplatform::class)

import kotlin.js.JsName

@JsName("other") fun shown() = "shown"

@Suppress("OPTIONAL_EXPECTATION_NOT_ON_EXPECTED")
@OptionalExpectation
annotation class Own

@Own fun marked() = "marked"

fun main() {
    println(marked())
    println(shown())
    println(Class.forName("MainKt").getDeclaredMethod("shown").annotations.size)
}
