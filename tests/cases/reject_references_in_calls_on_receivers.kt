// CASE: that no function takes
// REJECT: no function 'number' takes 0 arguments
// REJECT: no function 'two' takes 0 arguments
// REJECT: unresolved reference: gone
// REJECT: cannot infer type for type parameter 'R'. Specify it explicitly.
fun number(x: Int) = "number $x"
fun two(x: Any?, y: Any?) = "two"
fun Any.pick(f: () -> String) = "ext " + f()
class C {
    fun a() = run(::number)
    fun b() = run(::two)
    fun c() = pick(::number)
    fun d() = run(::gone)
    fun e() = with("text") { run(::number) }
}
