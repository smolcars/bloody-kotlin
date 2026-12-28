// A Java method that overrides a Kotlin member is that member for a Kotlin class below it: with a parameter of another
// nullability, and as the accessor of a property that an interface has too.
// FILE: org/jetbrains/annotations/NotNull.java
package org.jetbrains.annotations;

public @interface NotNull {}
// FILE: J.java
import org.jetbrains.annotations.NotNull;

public class J extends K {
    @Override public String any(@NotNull Object a) { return "java" + a; }
    @Override public String two(@NotNull Object a, Object b) { return "java" + a + b; }
}
// FILE: JVar.java
public class JVar extends KVar {
    @Override public String getE() { return "java"; }
    @Override public void setE(String s) {}
}
// FILE: Impl.java
public class Impl implements G<Integer> {
    private Integer f = 1;
    public Integer getFoo() { return f; }
    public void setFoo(Integer x) { f = x; }
    public Integer getBar() { return 7; }
}
// FILE: Base.java
public class Base { public void setPart(Integer x) {} }
// FILE: Mid.java
public class Mid extends Base { public Integer getPart() { return 1; } }
// FILE: Parts.java
public class Parts extends Mid implements HasPart {}
// FILE: Text.java
public class Text implements Generic<String> { public String getText() { return "class"; } }
// FILE: AlsoText.java
public interface AlsoText extends Generic<String> { String getText(); }
// FILE: One.java
public class One { public Integer getOne() { return 1; } }
// FILE: Ones.java
public class Ones extends One implements HasOne {}
// FILE: Opens.java
public class Opens extends Protected {
    @Override public Integer getNumber() { return 2; }
    @Override public Integer getOther() { return 3; }
}
// FILE: Left.java
public class Left implements LeftSide<Integer> { public Integer getSide() { return 1; } }
// FILE: Right.java
public interface Right extends RightSide<Integer> { default Integer getSide() { return 2; } }
// FILE: Near.java
public class Near implements HasDefault { public Integer getFar() { return 1; } }
// FILE: Nearer.java
public class Nearer extends Near {}
// FILE: Asks.java
public interface Asks extends HasFar { Integer getFar(); }
// FILE: Main.kt
interface HasDefault { val far: Int? get() = 0 }
interface HasFar { val far: Int? }
class ClassAnswers : Near(), Asks
class SuperclassAnswers : Nearer(), Asks

interface LeftSide<T> { val side: T }
interface RightSide<T> { val side: T }
class BothSides : Left(), Right { override val side: Int? = 3 }

interface Generic<T> { val text: T }
interface OwnText : Generic<String> { override val text: String }
class TwoTexts : Text(), AlsoText { override val text: String = "x" }
class ThreeTexts : Text(), AlsoText, OwnText { override val text: String = "y" }

interface HasOne { val one: Int? get() = 5 }
interface GenericOne<T> { val one: T }
class OneOnly : Ones(), GenericOne<Int?>

abstract class Protected {
    protected abstract val number: Int?
    protected open val other: Int? = 1
}
interface Public { val number: Int?; val other: Int? }
class IsPublic : Opens(), Public

interface HasPart { var part: Int? }
interface MorePart : HasPart { override var part: Int? }
class OwnPart : Parts() { override var part: Int? = 3 }
class BothParts : MorePart, Parts()

open class K {
    open fun any(a: Any?) = "any$a"
    open fun two(a: Any?, b: Any?) = "two$a$b"
}

class NonNull : J() {
    override fun any(a: Any) = "nonnull$a"
    override fun two(a: Any, b: Any?) = "nonnull$a$b"
}

class Nullable : J() {
    override fun any(a: Any?) = "nullable$a"
}

open class KVar { open var e = "kotlin" }

class Inherits : JVar()

interface G<T> {
    var foo: T
    val bar: T
}

interface C : G<Int> {
    override var foo: Int
    override val bar: Int
}

class Both : C, Impl()
class Swapped : Impl(), C
open class Below : Impl()
class Further : Below(), C

fun main() {
    val all = listOf<K>(K(), J(), NonNull(), Nullable())
    println(all.map { it.any(1) + it.two(2, null) })
    println(Inherits().e)
    for (c in listOf<C>(Both(), Swapped(), Further())) {
        c.foo += 5
        println("${c.foo} ${c.bar} ${(c as G<Int>).foo} ${(c as Impl).foo}")
    }
    for (t in listOf<Text>(TwoTexts(), ThreeTexts())) println(t.text + (t as AlsoText).text + (t as Generic<*>).text)
    println("${OneOnly().one} ${(OneOnly() as GenericOne<*>).one} ${(OneOnly() as HasOne).one}")
    println("${(BothSides() as LeftSide<*>).side} ${(BothSides() as Right).side}")
    println("${IsPublic().number} ${(IsPublic() as Public).other}")
    println("${ClassAnswers().far} ${(SuperclassAnswers() as HasFar).far} ${(SuperclassAnswers() as HasDefault).far}")
    for (p in listOf<HasPart>(OwnPart(), BothParts())) {
        p.part = 4
        println(p.part)
    }
}
