// CASE: inheritedInnerQualifiedRawType
// FILE: Outer.java
public class Outer<T> {
    public class Inner {
        public T get() { return null; }
        public void put(T t) {}
    }
}
// FILE: Sub.java
public class Sub extends Outer<String> {
    public Sub.Inner viaSubclass() { return null; }
    public Outer.Inner viaDeclaringOuter() { return null; }
}
// FILE: test.kt
fun consumeString(s: String) {}

fun test(s: Sub) {
    consumeString(s.viaSubclass().get())
    s.viaSubclass().put("")
    s.viaDeclaringOuter().put(1)
}
// FILE: Main.kt
fun main() {}
// CASE: innerQualifiedNotRaw
// NAMES:
// FILE: Outer.java
public class Outer<T> {
    public class Inner {
        public void put(T t) {}
    }
}
// FILE: Sub.java
public class Sub extends Outer<String> {
    public Sub.Inner viaSubclass() { return null; }
}
// FILE: test.kt
fun test(s: Sub) {
    s.viaSubclass().put(1)
}
// CASE: OwnNestedClassAndTypeParameterWithSameNames
// FILE: a/x.java
package a;

public class x<T extends CharSequence> {
    public static class T {}
    public T getT() { return null; }
}
// FILE: test.kt
package test

import a.*

fun test() = x<String>().getT().length
// FILE: Main.kt
fun main() {}
// CASE: nullabilityForFlexibleArgumentsIncorporation
// FILE: AbstractComparableAssert.java
public abstract class AbstractComparableAssert<S extends AbstractComparableAssert<S, A>, A extends Comparable<? super A>> {
    public S isGreaterThan(A other) { return null; }
}
// FILE: ObjectAssert.java
public class ObjectAssert {
    public void inObject() {}
}
// FILE: Assertions.java
public class Assertions {
    public static ObjectAssert assertThat(Object actual) { return null; }
    public static <T extends Comparable<? super T>> AbstractComparableAssert<?,T> assertThat(T actual) { return null; }
}
// FILE: test.kt
abstract class MyComparableClass : Comparable<MyComparableClass>

fun test(a: MyComparableClass?) {
    Assertions.assertThat(a).inObject()
}
// FILE: Main.kt
fun main() {}
// CASE: TypeParameterWarning
// NAMES:
// FILE: ObjectNode.java
public interface ObjectNode {
    <T extends JsonNode> T set(String fieldName, JsonNode value);
}
// FILE: JsonNode.java
public class JsonNode {}
// FILE: test.kt
interface JsonObject
class SomeJsonObject() : JsonObject

fun String.put(value: JsonObject?, node: ObjectNode) {
    select(node.set(this, null), Unit)
    if (value == null) node.set(this, null)
    else if (value is SomeJsonObject) Unit
    when (value) {
        null -> node.set(this, null)
        is SomeJsonObject -> Unit
        else -> TODO()
    }
}

fun <K> select(vararg values: K): K = values[0]
// CASE: tpAsReifiedDeprecationWarnings
// NAMES:
// ONLY OURS: test.kt:1:25: warning: TYPE_INTERSECTION_AS_REIFIED_DEPRECATION_WARNING
// ONLY JETBRAINS: test.kt:1:18: warning: TYPE_INTERSECTION_AS_REIFIED_DEPRECATION_WARNING
// FILE: J.java
public class J {
    public static String str = "J";
}
// FILE: test.kt
fun getArray() = arrayOf(1, J.str)
// CASE: overridesWithFlexibleBase2
// FILE: Base.kt
interface Base<B> {
    fun B.foo()
    fun (B & Any).bar()
}
// FILE: Foo.java
public interface Foo<T> extends Base<T> {
    void foo(T t);
    void bar(T t);
}
// FILE: Impl.kt
class FooImpl<E> : Foo<E> {
    override fun E.foo() {}
    override fun (E & Any).bar() {}
}

class FooImpl2<E> : Foo<E> {
    override fun (E & Any).foo() {}
    override fun (E & Any).bar() {}
}
// FILE: Main.kt
fun main() {}
// CASE: overrideWithFlexibleBaseBox
// NAMES:
// ONLY OURS: main.kt:6:14: NOTHING_TO_OVERRIDE
// ONLY JETBRAINS: main.kt:6:5: NOTHING_TO_OVERRIDE
// FILE: KotlinBox.kt
class KotlinBox<T>
// FILE: Foo.java
public interface Foo<T> {
    void foo(KotlinBox<? extends T> t);
}
// FILE: main.kt
class FooImpl1<E1> : Foo<E1> {
    override fun foo(t: KotlinBox<out E1?>) {}
}

class FooImpl3<E1> : Foo<E1> {
    override fun foo(t: KotlinBox<out E1 & Any>) {}
}
// CASE: overrideWithFlexibleBaseBox2
// NAMES:
// ONLY OURS: main.kt:2:14: NOTHING_TO_OVERRIDE
// ONLY JETBRAINS: main.kt:2:5: NOTHING_TO_OVERRIDE
// FILE: KotlinBox.kt
class KotlinBox<T>
// FILE: KotlinBase.kt
interface KotlinBase<T> {
    fun test2(a: KotlinBox<in T>)
}
// FILE: Foo.java
public interface Foo<T> extends KotlinBase<T> {}
// FILE: main.kt
class FooImpl1<E1> : Foo<E1> {
    override fun test2(a: KotlinBox<in E1 & Any>) {}
}
// CASE: enumEntryAliasedToAnotherEntry
// NAMES:
// FILE: test.kt
import kotlin.DeprecationLevel.WARNING as ERROR

@Deprecated("", level = ERROR)
fun aliasedLevel() {}

fun use() {
    aliasedLevel()
}
