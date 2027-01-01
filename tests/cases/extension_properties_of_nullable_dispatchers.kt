// CASE: a global property behind a dispatch receiver that may be null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun main() { with(null as S?) { with(R()) { x = 7; println(x); x += 1; println(x); x++; println(x) } } }
// CASE: a property of the class around behind a dispatch receiver that may be null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
class C {
    var x = 9
    fun f() { with(null as S?) { with(R()) { x = 2; println(x); x += 1; println(x) } } }
}
fun main() { C().f() }
// CASE: an outer dispatch receiver that isn't null
class R
class S(val n: Int) { var R.x: Int get() = n; set(v) { println("member $n $v") } }
fun main() { with(S(1)) { with(null as S?) { with(R()) { x = 7; println(x); x += 1 } } } }
// CASE: a function value of an outer dispatch receiver
class R
class S(val n: Int) { val R.f: (Int) -> Unit get() = { println("$n $it") } }
fun main() { with(S(1)) { with(null as S?) { with(R()) { f(7) } } } }
// CASE: a dispatch receiver that is checked for null
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun S?.f() { with(R()) { if (this@f != null) { x = 7; println(x) } else { x = 8; println(x) } } }
fun main() { S().f(); null.f(); println(x) }
// CASE: a global val behind a dispatch receiver that may be null
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
val x: Int = 5
fun main() { with(null as S?) { with(R()) { x = 7; x += 1; println(x) } } }
// CASE: nothing else has the name
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
fun main() { with(null as S?) { with(R()) { x = 7; println(x); x += 1; x++ } } }
// CASE: nothing else has the name of a val
// NAMES:
class R
class S { val R.x: Int get() = 1 }
fun main() { with(null as S?) { with(R()) { println(x); x = 7 } } }
// CASE: an explicit receiver doesn't go on to a global property
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") } }
var x: Int = 5
fun main() { with(null as S?) { with(R()) { this.x = 7; println(this.x); R().x = 1; println(R().x) } } }
// CASE: a function value of a dispatch receiver that may be null
// NAMES:
class R
class S { val R.f: (Int) -> Unit get() = { println(it) } }
fun main() { with(null as S?) { with(R()) { f(7) } } }
// CASE: a function beside a function value of a dispatch receiver that may be null
class R
class S { val R.f: (Int) -> Unit get() = { println("member $it") } }
fun f(i: Int) { println("global $i") }
fun main() { with(null as S?) { with(R()) { f(7) } } }
// CASE: another name in the value that is assigned
// NAMES:
class R
class S { var R.x: Int get() = 1; set(v) { println("member $v") }; var R.y: Int get() = 1; set(v) {} }
var y = 3
fun main() { with(null as S?) { with(R()) { x = run { y = 4; y } } } }
