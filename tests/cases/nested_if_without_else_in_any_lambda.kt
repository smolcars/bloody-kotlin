// Braced `else { if (d) ... }` is a value expression (its else block has type Unit), while unbraced
// `else if (d) ...` without a final `else` is a Unit statement. Neither may crash codegen when
// branches join primitives with unsigned or value classes as `Any`.

// CASE: reported nested if with UInt and braced else-if
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            println(runIt { if (c) { if (d) 1 else 2u } else { if (d) 3 } })
        }
    }
}

// CASE: all four unsigned types beside primitives in braced else-if
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { if (d) 1.toByte() else 2u.toUByte() } else { if (d) 3 } }
            val b = runIt { if (c) { if (d) 1.toShort() else 2u.toUShort() } else { if (d) 3 } }
            val i = runIt { if (c) { if (d) 1 else 2u } else { if (d) 3 } }
            val l = runIt { if (c) { if (d) 1L else 2uL } else { if (d) 3 } }
            println("$a $b $i $l")
        }
    }
}

// CASE: value classes beside primitives and String in braced else-if
@JvmInline value class VI(val v: Int)
@JvmInline value class VL(val v: Long)
@JvmInline value class VS(val v: String)

fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { if (d) 1 else VI(2) } else { if (d) 3 } }
            val b = runIt { if (c) { if (d) 1L else VL(2L) } else { if (d) 3 } }
            val s = runIt { if (c) { if (d) 1 else VS("x") } else { if (d) 3 } }
            val u = runIt { if (c) { if (d) 1u else VI(2) } else { if (d) 3 } }
            println("$a $b $s $u")
        }
    }
}

// CASE: unbraced else-if without final else as Any lambda result
@JvmInline value class VI(val v: Int)
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { if (d) 1 else 2u } else if (d) 3 }
            val b = runIt { if (c) { if (d) 1 else "s" } else if (d) 3 }
            val v = runIt { if (c) { if (d) 1 else VI(2) } else if (d) 3 }
            val l = runIt { if (c) { if (d) 1L else 2uL } else if (d) 3 }
            println("$a $b $v $l")
        }
    }
}

// CASE: three-deep else-if chain without vs with final else
fun runIt(f: () -> Any) = f()

fun main() {
    for (a in listOf(false, true)) {
        for (b in listOf(false, true)) {
            for (c in listOf(false, true)) {
                val noElse = runIt { if (a) 1 else if (b) 2u else if (c) 3L }
                val withElse = runIt { if (a) 1 else if (b) 2u else if (c) 3L else 4uL }
                println("$noElse | $withElse")
            }
        }
    }
}

// CASE: nested when inside braced and unbraced else-if
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { when { d -> 1; else -> 2u } } else { if (d) 3 } }
            val b = runIt { if (c) { when { d -> 1; else -> 2u } } else if (d) 3 }
            println("$a | $b")
        }
    }
}

// CASE: nested try-catch inside braced and unbraced else-if
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { try { if (d) 1 else throw RuntimeException() } catch (_: Exception) { 2u } } else { if (d) 3 } }
            val b = runIt { if (c) { try { if (d) 1 else throw RuntimeException() } catch (_: Exception) { 2u } } else if (d) 3 }
            println("$a | $b")
        }
    }
}

// CASE: nested elvis inside braced and unbraced else-if
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val n: Int? = if (d) 1 else null
            val a = runIt { if (c) { n ?: 2u } else { if (d) 3 } }
            val b = runIt { if (c) { n ?: 2u } else if (d) 3 }
            println("$a | $b")
        }
    }
}

// CASE: if without else in then-branch beside value in else-branch
@JvmInline value class VI(val v: Int)
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { if (c) { if (d) 1 } else { if (d) 2 else 3u } }
            val b = runIt { if (c) { if (d) 1 } else 2u }
            val v = runIt { if (c) { if (d) 1 } else VI(4) }
            println("$a | $b | $v")
        }
    }
}

// CASE: deeply nested if-without-else in both branches
@JvmInline value class VI(val v: Int)
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            for (e in listOf(false, true)) {
                println(runIt {
                    if (c) {
                        if (d) { if (e) 1 else 2u } else { if (e) 3 }
                    } else {
                        if (d) 4L else VI(5)
                    }
                })
            }
        }
    }
}

// CASE: braced if-without-else inside when and try as Any
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { when { c -> if (d) 1 else 2u; else -> { if (d) 3 } } }
            val b = runIt { try { if (c) { if (d) 1 else 2u } else { if (d) 3 } } catch (_: Exception) { 0 } }
            println("$a | $b")
        }
    }
}

// CASE: as function return value and in run and let
@JvmInline value class VI(val v: Int)

fun retExpr(c: Boolean, d: Boolean): Any = if (c) { if (d) 1 else 2u } else { if (d) 3; Unit }
fun retStmt(c: Boolean, d: Boolean): Any { return if (c) { if (d) 1L else VI(2) } else { if (d) 3; Unit } }
fun retRun(c: Boolean, d: Boolean): Any = run { if (c) { if (d) 1 else 2u } else { if (d) 3 } }

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val r1 = retExpr(c, d)
            val r2 = retStmt(c, d)
            val r3 = retRun(c, d)
            val r4: Any = 1.let { if (c) { if (d) it else 2u } else { if (d) 3 } }
            println("$r1 | $r2 | $r3 | $r4")
        }
    }
}

// CASE: as function argument
@JvmInline value class VI(val v: Int)

fun take(x: Any) = "${x.javaClass.simpleName}:$x"

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            println(take(run { if (c) { if (d) 1 else 2u } else { if (d) 3 } }))
            println(take(run { if (c) { if (d) 1 else VI(2) } else { if (d) 3 } }))
            println(take(if (c) { if (d) 1.toByte() else 2u.toUByte() } else { if (d) 3; Unit }))
        }
    }
}

// CASE: subjectless when without else in Any lambda
fun runIt(f: () -> Any) = f()

fun main() {
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val a = runIt { when { c -> if (d) 1 else 2u } }
            println(a)
        }
    }
}

// CASE: braced else-if without else rejected outside lambda tail
// NAMES:
fun f(c: Boolean, d: Boolean): Any = if (c) { if (d) 1 else 2u } else { if (d) 3 }
fun take(x: Any) = x
fun g(c: Boolean, d: Boolean) = take(if (c) { if (d) 1 else 2u } else { if (d) 3 })

// CASE: side effects preserved in unbraced else-if statement
fun runIt(f: () -> Any) = f()

fun main() {
    var log = ""
    for (c in listOf(false, true)) {
        for (d in listOf(false, true)) {
            val r = runIt {
                if (c) { log += "T"; if (d) 1 else 2u } else if (d) { log += "E"; 3 }
            }
            println("$r ($log)")
        }
    }
}

// CASE: unbraced else-if without final else rejected as expression
// NAMES:
fun f(c: Boolean, d: Boolean): Any = if (c) { if (d) 1 else 2u } else if (d) 3
