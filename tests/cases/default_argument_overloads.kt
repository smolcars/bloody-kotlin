fun b(host: String?, vararg path: String) = "1"
fun b(host: String? = null, q1: Pair<String, String>? = null, q2: Pair<String, String>? = null) = "2"
fun b(host: String? = null, qs: Map<String, String>? = null, vararg path: String) = "3"
fun b(host: String? = null, qs: Map<String, String>? = null) = "4"
fun main() { println(b()); println(b("h")); println(b("h", "p")); println(b("h", "a" to "b")); println(b(host = "h")) }
