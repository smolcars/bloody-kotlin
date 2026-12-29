// A Java method with the name of a Kotlin property's getter is that getter if a Java type has both, its own or inherited. It isn't if only a
// Kotlin class has both, nor is a setter ever.
// FILE: lib/K.kt
package lib

interface HasG { val g: Int }
interface HasVar { var g: Int }
interface OfInt { val Int.g: Int }
interface Generic<T> { val g: T }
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

fun main() {
    println(listOf<Gets>(A(), C(), D(), G(), H()).map { it.g() })
    println(listOf(A().g, B().g, C().g, D().g, F().g, G().g, H().g, I(A()).g))
    println(with(E()) { 4.g } + (E() as OfReceiver).run { 5.g })
}
fun Gets.g(): Int = getG()
// CASE: refused
// MESSAGES:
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
// CASE: unresolved
// MESSAGES:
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

fun gets(x: Gets) = x.getG()
fun c(x: C) = x.getG()
fun set(x: D) = x.setG(1)
fun setsBoth(x: SetsBoth) = x.setG(1)
fun e(x: E) = x.setG(1)
fun f(x: F) = x.getX("a")
