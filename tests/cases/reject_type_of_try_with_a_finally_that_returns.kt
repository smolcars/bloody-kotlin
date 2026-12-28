// REJECT: mismatch
fun f(x: String): Int {
    val a: Int = try { x } finally { return 1 }
}
