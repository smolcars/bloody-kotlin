// A Java method with the name of a Kotlin property's getter is that getter if a Java type has both, its own or inherited. It isn't if only a
// Kotlin class has both, nor is a setter ever.
// FILE: lib/K.kt
package lib

interface HasG { val g: Int }
interface HasVar { var g: Int }
interface OfInt { val Int.g: Int }
interface Generic<T> { val g: T }
interface OfT<T> { val T.g: Int }
interface OfTInt : OfT<Int>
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

fun main() {
    println(listOf<Gets>(A(), C(), D(), G(), H()).map { it.g() })
    println(listOf(A().g, B().g, C().g, D().g, F().g, G().g, H().g, I(A()).g))
    println(with(E()) { 4.g } + (E() as OfReceiver).run { 5.g })
    println(listOf(J(A()).g, J(A()).g(), K().x, K().getX("ab"), L().getG("abc"), with(L()) { 4.g }, with(M()) { "fives".g }, with(N()) { 6.g }))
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
abstract class O : Gets, Both { override val g = 1 }
abstract class P : Gets, Both
interface Q : Gets, Both { override val g: Int }
interface R : Gets, Both
abstract class S : GetsByClass(), Gets { override val g = 1 }
abstract class T : GetsByClass(), Gets
interface U : Both
abstract class V : U, Gets { override val g = 1 }
abstract class W : U, Both { override val g = 1 }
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

fun gets(x: Gets) = x.getG()
fun c(x: C) = x.getG()
fun set(x: D) = x.setG(1)
fun setsBoth(x: SetsBoth) = x.setG(1)
fun e(x: E) = x.setG(1)
fun f(x: F) = x.getX("a")
fun besideOther(x: BesideOther) = x.getX("a")
fun extOther(x: ExtOther) = x.getG("a")
