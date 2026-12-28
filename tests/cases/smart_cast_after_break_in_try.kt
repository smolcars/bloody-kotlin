// A loop can only add to a number or a String that it keeps smart cast, so that
// it still is one after a break in a try, a catch, a finally or a lambda.
fun a(): Int { var r: Int? = null; r = 1; for (i in 0..3) { try { if (i == 2) break } finally { r += 1 } }; return r }
fun b(p: Int?): Int { var r = p; if (r == null) return 0; for (i in 0..3) { try { r += 1 } catch (e: Exception) { break } finally { println() } }; return r }
fun c(p: Int?): Int { var r = p; if (r == null) return 0; for (i in 0..3) { try { r += 1; error("") } catch (e: Exception) { break } }; return r }
fun d(p: String?): Int { var r = p; if (r == null) return 0; for (i in 0..3) { try { r += "a" } finally { r += "b"; if (i == 2) break } }; return r.length }
fun f(p: Any): Int { var r = p; if (r !is Int) return 0; for (i in 0..3) { try { if (i == 1) break } finally { r += 1 } }; return r + 1 }
fun g(p: Int?): Int { var r = p; if (r == null) return 0; for (i in 0..3) { r += 1; run { if (i == 1) break } }; return r }
fun while_a(): Int { var i = -1; var r: Int? = null; r = 1; while (i++ < 3) { try { if (i == 2) break } finally { r += 1 } }; return r }
fun while_b(p: Int?): Int { var i = -1; var r = p; if (r == null) return 0; while (i++ < 3) { try { r += 1 } catch (e: Exception) { break } finally { println() } }; return r }
fun while_c(p: Int?): Int { var i = -1; var r = p; if (r == null) return 0; while (i++ < 3) { try { r += 1; error("") } catch (e: Exception) { break } }; return r }
fun while_d(p: String?): Int { var i = -1; var r = p; if (r == null) return 0; while (i++ < 3) { try { r += "a" } finally { r += "b"; if (i == 2) break } }; return r.length }
fun while_f(p: Any): Int { var i = -1; var r = p; if (r !is Int) return 0; while (i++ < 3) { try { if (i == 1) break } finally { r += 1 } }; return r + 1 }
fun while_g(p: Int?): Int { var i = -1; var r = p; if (r == null) return 0; while (i++ < 3) { r += 1; run { if (i == 1) break } }; return r }
fun main() {
    println("${a()} ${while_a()}")
    println("${b(1)} ${while_b(1)}")
    println("${c(1)} ${while_c(1)}")
    println("${d("x")} ${while_d("x")}")
    println("${f(1)} ${while_f(1)}")
    println("${g(1)} ${while_g(1)}")
}
