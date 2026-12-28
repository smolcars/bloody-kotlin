// An exception of error() is on the line of its call if the message has a try or a branch.
fun t1(): Nothing {
    error(
        "a" + try { "yes" }
        catch (e: Exception) {
            "no"
        }
    )
}
fun t2(s: String): Nothing {
    error(
        if (s == "") try { "yes" }
        catch (e: Exception) {
            "no"
        } else
            "x"
    )
}
fun t3(): Nothing {
    error(
        run {
            try { "yes" }
            catch (e: Exception) {
                "no"
            } }
    )
}
fun t4(s: String): Nothing = error(
    s.reversed()
)
inline fun same(s: String) = s
fun t5(s: String): Nothing = error(
    same(s)
)
fun main() {
    for (f in listOf<() -> Any>({ t1() }, { t2("") }, { t2("x") }, { t3() }, { t4("cba") }, { t5("own") }))
        println(try { f() } catch (e: Throwable) { "${e.message} ${e.stackTrace.first { it.methodName[0] == 't' }.lineNumber}" })
}
