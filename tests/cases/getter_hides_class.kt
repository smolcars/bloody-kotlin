import r.R
import r.R.string
import r.R.drawable
import java.util.concurrent.TimeUnit
class P { enum class Act(val c: Int) { X(1); companion object { val z = 9 } }; fun f() = Act.X.c + Act.z + Act.values().size; fun getAct(i: Int): Act = Act.entries[i] }
class P2 { enum class Act(val c: Int) { X(1) }; fun f() = Act.X.c; companion object { fun getAct(i: Int): Act = Act.entries[i] } }
class P4 { fun getAct(i: Int) = i; fun f() = Act.X.name + Act.Y }
enum class Act { X; companion object { const val Y = "y" } }
class P5 { fun getObj(i: Int) = i; fun getObj() = 3; object Obj { val v = 5 }; fun f() = Obj.v }
object Q { fun getTimeUnit(n: Int): TimeUnit = make(); fun make(): TimeUnit { return TimeUnit.DAYS } }
class Screen : r.Ctx() {
    // getString(int) is no property, getDrawable() is one.
    fun f() = getString(string.title) + getString(R.string.title) + drawable + getColor(string.title)
    fun g() = with(this) { getString(string.title) + drawable }
}
object Obj2 : r.Ctx() { fun f() = getString(string.title) + drawable; class In { fun g() = getString(string.title) + drawable } }
class Kot { fun getString() = "kotlin"; fun getColor() = 3; fun f() = getString() + string.title }
fun r.Ctx.ext() = getString(string.title) + drawable + url
fun getAct() = 8
fun main() {
    println(P().f()); println(P2().f()); println(P4().f()); println(P5().f()); println(Q.make()); println(Screen().f()); println(Screen().g())
    println(Obj2.f()); println(Obj2.In().g()); println(Kot().f()); println(Obj2.ext())
}
// FILE: r/R.java
package r; public final class R { public static final class string { public static final int title = 1; } public static final class drawable { public static final int icon = 2; } }
// FILE: r/Ctx.java
package r; public class Ctx { public String getString(int i) { return "s" + i; } public String getDrawable() { return "d"; } public int getColor(int i) { return i * 2; } public String getURL() { return "u"; } }
