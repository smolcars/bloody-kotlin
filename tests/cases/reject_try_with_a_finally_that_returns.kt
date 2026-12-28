// REJECT: takes the receiver
fun inBranch(c: Boolean, x: String): Any {
    val a = if (c) try { x } finally { return 1 } else 2
    return a + 1
}
