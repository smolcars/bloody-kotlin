// CASE: tailrec in companion block
// NAMES: -XXLanguage:+CompanionBlocks
class C {
    companion {
        tailrec fun f() { f() }
        tailrec fun g(n: Int): Int = if (n == 0) 0 else C.g(n - 1)
        tailrec fun h(n: Int): Int = 1 + h(n - 1)
    }
}
// CASE: companion extension shadowed
// NAMES: -XXLanguage:+CompanionBlocks -XXLanguage:+CompanionExtensions
// OTHER COLUMNS: Main.kt:10:11
class C {
    fun member() {}
    companion {
        fun static() {}
        private fun hidden() {}
        fun other(x: Int) {}
    }
}
companion fun C.member() {}
companion fun C.static() {}
companion fun C.hidden() {}
companion fun C.other(x: String) {}
