// The inference gives up on some of these calls. If each level then checked its lambda twice, this
// would take minutes.

fun <T> later(f: () -> T): T = f()

fun main() {
    println(listOf(0).flatMap { a0 -> listOf(a0) + listOf(1).flatMap { a1 -> listOf(a1) + listOf(2).flatMap { a2 -> listOf(a2) + listOf(3).flatMap { a3 -> listOf(a3) + listOf(4).flatMap { a4 -> listOf(a4) + listOf(5).flatMap { a5 -> listOf(a5) + listOf(6).flatMap { a6 -> listOf(a6) + listOf(7).flatMap { a7 -> listOf(a7) + listOf(8).flatMap { a8 -> listOf(a8) + listOf(9).flatMap { a9 -> listOf(a9) + listOf(10).flatMap { a10 -> listOf(a10) + listOf(11).flatMap { a11 -> listOf(a11) + listOf(12).flatMap { a12 -> listOf(a12) + listOf(13).flatMap { a13 -> listOf(a13) + listOf(14).flatMap { a14 -> listOf(a14) + listOf(15).flatMap { a15 -> listOf(a15) + listOf(16).flatMap { a16 -> listOf(a16) + listOf(17).flatMap { a17 -> listOf(a17) + listOf(18).flatMap { a18 -> listOf(a18) + listOf(19).flatMap { a19 -> listOf(a19) + listOf(0) } } } } } } } } } } } } } } } } } } } })
    val c = true
    println(later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) later { listOf(if (c) 1L else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) } else null) })
}
