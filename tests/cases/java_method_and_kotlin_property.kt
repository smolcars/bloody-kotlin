// A Java method with the name of a Kotlin property's accessor is that accessor if a Java type has both, its own or inherited. For a `var` the
// Java type needs both accessors. It isn't one if only a Kotlin class has the method and the property.
// FILE: lib/K.kt
package lib

interface HasG { val g: Int }
interface HasVar { var g: Int }
interface OfInt { val Int.g: Int }
interface Generic<T> { val g: T }
interface OfT<T> { val T.g: Int }
interface OfTInt : OfT<Int>
interface OfVarInt { var Int.g: Int }
interface OfContext { context(a: Int) val g: Int }
interface HasString { val g: String }
open class WithG { open val g: Int = 1 }
open class WithVar { open var g: Int = 1 }
open class Beside {
    val x: Int = 1
    context(n: Int) val x: Int get() = n
}
// FILE: Gets.java
public interface Gets { int getG(); }
// FILE: Both.java
public interface Both extends Gets, lib.HasG {}
// FILE: Declares.java
public interface Declares extends lib.HasG { int getG(); }
// FILE: Below.java
public interface Below extends Declares {}
// FILE: OfReceiver.java
public interface OfReceiver extends lib.OfInt { int getG(int receiver); }
// FILE: OfString.java
public interface OfString extends lib.Generic<String> { String getG(); }
// FILE: GetsByClass.java
public abstract class GetsByClass extends lib.WithG implements Gets {}
// FILE: OnlyGets.java
public abstract class OnlyGets implements Gets {}
// FILE: Sets.java
public interface Sets { void setG(int value); }
// FILE: SetsBoth.java
public interface SetsBoth extends Sets, lib.HasVar {}
// FILE: DeclaresSet.java
public interface DeclaresSet extends lib.HasVar { void setG(int value); }
// FILE: SetsByClass.java
public abstract class SetsByClass extends lib.WithVar implements Sets {}
// FILE: TakesString.java
public interface TakesString { int getX(String s); }
// FILE: BesideOther.java
public abstract class BesideOther extends lib.Beside implements TakesString {}
// FILE: GetsOfString.java
public interface GetsOfString { int getG(String s); }
// FILE: ExtOther.java
public interface ExtOther extends lib.OfInt, GetsOfString {}
// FILE: OverT.java
public interface OverT extends lib.OfT<String> { int getG(String s); }
// FILE: OverTInt.java
public interface OverTInt extends lib.OfTInt { int getG(Integer s); }
// FILE: GetsAndSets.java
public interface GetsAndSets { int getG(); void setG(int value); }
// FILE: DeclaresVar.java
public interface DeclaresVar extends lib.HasVar { int getG(); void setG(int value); }
// FILE: InheritsVar.java
public interface InheritsVar extends lib.HasVar, GetsAndSets {}
// FILE: VarByClass.java
public abstract class VarByClass extends lib.WithVar implements GetsAndSets {}
// FILE: DeclaresGetOfVar.java
public interface DeclaresGetOfVar extends lib.HasVar { int getG(); }
// FILE: GetsOfVar.java
public interface GetsOfVar extends lib.HasVar, Gets {}
// FILE: OfVarReceiver.java
public interface OfVarReceiver extends lib.OfVarInt { int getG(int receiver); void setG(int receiver, int value); }
// FILE: Boxed.java
public interface Boxed extends lib.OfInt { int getG(Integer receiver); }
// FILE: BoxedContext.java
public interface BoxedContext extends lib.OfContext { int getG(Integer context); }
// FILE: GetsObject.java
public interface GetsObject { Object getG(); }
// FILE: StringAndObject.java
public interface StringAndObject extends lib.HasString, GetsObject {}
// FILE: Calls.java
public class Calls {
    public static String all(OverTInt a, Boxed b, BoxedContext c, DeclaresVar d, OfVarReceiver e) {
        d.setG(5);
        e.setG(6, 7);
        return a.getG(1) + " " + b.getG(2) + " " + c.getG(3) + " " + d.getG() + " " + e.getG(8);
    }
}
// CASE: implemented
// FILE: Main.kt
import lib.*

class A : Both { override val g = 1 }
class B : Below { override val g = 2 }
class C : GetsByClass()
class D : GetsByClass() { override val g = 4 }
class E : OfReceiver { override val Int.g: Int get() = this + 1 }
class F : OfString { override val g = "six" }
interface KotlinBetween : Both
class G : KotlinBetween { override val g = 9 }
class H : WithG(), KotlinBetween
class I(h: HasG) : Declares, HasG by h
class J(b: Both) : Both by b
class K : BesideOther() { override fun getX(s: String?) = s!!.length }
class L : ExtOther {
    override val Int.g: Int get() = this
    override fun getG(s: String?) = s!!.length
}
class M : OverT { override val String.g: Int get() = length }
class N : OverTInt { override val Int.g: Int get() = this }
class O : DeclaresVar { override var g = 1 }
class P : InheritsVar { override var g = 1 }
interface VarBetween : DeclaresVar
class Q : VarBetween { override var g = 1 }
class R(x: DeclaresVar) : DeclaresVar by x
class S(x: InheritsVar) : InheritsVar by x
class T : VarByClass()
class U : VarByClass() { override var g = 3 }
class V : OfVarReceiver {
    var set = 0
    override var Int.g: Int get() = this + set; set(value) { set = value }
}
class W : Boxed { override val Int.g: Int get() = this * 2 }
class X : BoxedContext { context(a: Int) override val g: Int get() = a * 3 }

fun main() {
    println(listOf<Gets>(A(), C(), D(), G(), H()).map { it.g() })
    println(listOf(A().g, B().g, C().g, D().g, F().g, G().g, H().g, I(A()).g))
    println(with(E()) { 4.g } + (E() as OfReceiver).run { 5.g })
    println(listOf(J(A()).g, J(A()).g(), K().x, K().getX("ab"), L().getG("abc"), with(L()) { 4.g }, with(M()) { "fives".g }, with(N()) { 6.g }))
    val s = S(P())
    s.g = 7
    println(listOf(s.g, Q().g, T().g, U().g, R(O()).g))
    println(Calls.all(N(), W(), X(), R(O()), V()))
}
fun Gets.g(): Int = getG()
// CASE: refused
// NAMES:
// FILE: Main.kt
import lib.*

class A : HasG, Gets { override val g = 1 }
class B : WithG(), Gets
class C : Gets, Both { override val g = 1 }
class D : Gets, Declares { override val g = 1 }
class E : OnlyGets(), HasG { override val g = 1 }
class F : SetsBoth { override var g = 1 }
class G : DeclaresSet { override var g = 1 }
class H : SetsByClass()
class I : SetsByClass() { override var g = 1 }
class J : WithVar(), Sets
class K : Beside(), TakesString
interface KotlinJoins : Gets, HasG
class L : KotlinJoins { override val g = 1 }
class M : BesideOther()
class N : ExtOther { override val Int.g: Int get() = this }
class O : DeclaresGetOfVar { override var g = 1 }
class P : GetsOfVar { override var g = 1 }
class Q : StringAndObject { override val g = "" }
// CASE: clashes
// NAMES:
// FILE: Main.kt
import lib.*

abstract class A : Gets, Both { override val g = 1 }
abstract class B : Gets, Both
interface C : Gets, Both { override val g: Int }
interface D : Gets, Both
abstract class E : GetsByClass(), Gets { override val g = 1 }
abstract class F : GetsByClass(), Gets
interface Between : Both
abstract class G : Between, Gets { override val g = 1 }
abstract class H : Between, Both { override val g = 1 }
// CASE: unresolved
// NAMES:
// FILE: Main.kt
import lib.*

abstract class A : Both
abstract class B : GetsByClass()
abstract class C : WithG(), Gets
abstract class D : DeclaresSet
abstract class E : WithVar(), Sets
abstract class F : Beside(), TakesString
interface KotlinBetween : Both

fun both(x: Both) = x.getG()
fun below(x: Below) = x.getG()
fun byClass(x: GetsByClass) = x.getG()
fun ofReceiver(x: OfReceiver) = x.getG(1)
fun a(x: A) = x.getG()
fun b(x: B) = x.getG()
fun between(x: KotlinBetween) = x.getG()
fun getOfVar(x: D) = x.getG()
fun overString(x: OverT) = x.getG("a")
fun overInt(x: OverTInt) = x.getG(1)
fun declaresVar(x: DeclaresVar) = x.getG()
fun setVar(x: DeclaresVar) = x.setG(1)
fun inheritsVar(x: InheritsVar) = x.setG(1)
fun varByClass(x: VarByClass) = x.setG(1)
fun ofVarReceiver(x: OfVarReceiver) = x.setG(1, 2)
fun boxed(x: Boxed) = x.getG(1)
fun boxedContext(x: BoxedContext) = x.getG(1)

fun gets(x: Gets) = x.getG()
fun c(x: C) = x.getG()
fun set(x: D) = x.setG(1)
fun setsBoth(x: SetsBoth) = x.setG(1)
fun e(x: E) = x.setG(1)
fun f(x: F) = x.getX("a")
fun besideOther(x: BesideOther) = x.getX("a")
fun extOther(x: ExtOther) = x.getG("a")
fun getOfVarOnly(x: DeclaresGetOfVar) = x.getG()
fun getsOfVar(x: GetsOfVar) = x.getG()
fun stringAndObject(x: StringAndObject) = x.getG()
