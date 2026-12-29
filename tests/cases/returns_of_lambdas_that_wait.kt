fun <T> count(f: () -> T): Int { f(); return 1 }
fun <T> later(f: () -> T): T = f()
fun <T> given(x: T): T = x
val results = later { count { n@{ x: Int -> if (x > 1) return@n 1; 2 } } }
val named = later { later { count { n@{ x: Int -> if (x > 1) return@n; println(x) } } } }
fun main() {
    println("$results $named")
    later { count { n@{ x: Int -> if (x > 1) return@n "a"; "b" } } }
    val whole = later { later { n@{ x: Int -> if (x > 1) return@n "a$x"; "b" } } }
    println(whole(1) + whole(2))
    val listed: List<(Int) -> String> = later { listOf(later { n@{ x -> if (x > 1) return@n "c$x"; "d" } }) }
    println(listed.map { it(1) + it(2) })
    println(later { count { given(n@{ x: Int -> run { if (x > 1) return@n 3; 4 } }) } })
    val inBranch = later { count { if (whole(1) == "b") m@{ x: Int -> if (x > 1) return@m 5; 6 } else { x: Int -> x } } }
    println(inBranch)
}
