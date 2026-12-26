package p
// A file can begin with a byte order mark.
fun main() { println(two()) }
// FILE: Two.kt
﻿@file:JvmName("Two")
package p
fun two() = Exception().stackTrace[0].run { "$className $lineNumber" }
