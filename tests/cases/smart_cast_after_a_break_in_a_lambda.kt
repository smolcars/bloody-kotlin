fun <T> later(f: () -> T): T = f()
fun f(r: String?): Int {
    while (true) { run { if (r != null) break } }
    return r.length
}
fun main() { println(f("abc")) }
