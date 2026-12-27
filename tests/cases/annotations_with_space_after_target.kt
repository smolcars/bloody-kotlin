// MESSAGES:
@file: Mark
@set: Mark
var a = 1

@set: Mark val b = 1
@set:Mark val c = 1
@set: Missing var d = 1
@get: Mark(1) var e = 1
fun f(@set: Mark x: Int) = x

annotation class Mark
