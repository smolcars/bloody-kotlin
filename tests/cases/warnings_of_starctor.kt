// FILE: lexer.kt
package lexer

sealed class Json(val lenient: Boolean) {
    companion object Default : Json(false)
}

fun StringLexer(json: Json, source: String) = StringLexer(source, json.lenient)

open class StringLexer(val source: String, val lenient: Boolean)

class Date(val year: Int, val month: Int, val day: Int)

@Suppress("INVISIBLE_MEMBER", "INVISIBLE_REFERENCE") // ERROR_SUPPRESSION
@kotlin.internal.LowPriorityInOverloadResolution
fun Date(year: Int, monthNumber: Int, dayOfMonth: Int): Date = Date(year, monthNumber, dayOfMonth)
// FILE: use.kt
// The errors kotlinc 2.5.0 reports below, as TestStarImportedCtorAndFun reads them:
// none. A star import brings a class and a function of its name, and the call
// takes the one its arguments' types fit, as in kotlinx.serialization's JSON
// format: the function, for a companion object of type Json.
package use

import lexer.*

abstract class Primitive { abstract val content: String }

fun Primitive.lexer() = StringLexer(Json.Default, content).source
fun parse(text: String) = StringLexer(text, true).source

// The constructor wins over a @LowPriorityInOverloadResolution function, as
// kotlinx-datetime's LocalDate(year, month, day).
fun date(year: Int, month: Int, day: Int) = Date(year, month, day).day
// NAMES:
