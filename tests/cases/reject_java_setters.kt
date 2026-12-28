// What a Java property does not take: a setter for a raw type is none for a type with arguments, nor the other way round, and a projection takes nothing, also through a setter that takes more.
// FILE: lib/l/RawGetter.java
package l;
public class RawGetter { public java.util.List getX() { return null; } public void setX(java.util.List<String> v) {} }
// FILE: lib/l/RawSetter.java
package l;
public class RawSetter { public java.util.List<String> getX() { return null; } public void setX(java.util.List v) {} }
// FILE: lib/l/RawArgument.java
package l;
import java.util.*;
public class RawArgument { public Map<String, List> getX() { return null; } public void setX(Map<String, List<String>> v) {} }
// FILE: lib/l/Wide.java
package l;
public class Wide<T> { public Object getX() { return null; } public void setX(Object v) {} }
// FILE: lib/l/Narrow.java
package l;
public class Narrow<T> extends Wide<T> { @Override public T getX() { return null; } }
// FILE: lib/l/Lists.java
package l;
public class Lists<T> extends Wide<T> { @Override public java.util.List<T> getX() { return null; } }
// FILE: lib/Lib.kt
package lib
class Lib
// FILE: Use.kt
import l.*
// CASE: raw getter
// REJECT: val cannot be reassigned
fun main() { RawGetter().x = listOf("a") }
// CASE: raw setter
// REJECT: val cannot be reassigned
fun main() { RawSetter().x = listOf("a") }
// CASE: raw argument
// REJECT: val cannot be reassigned
fun main() { RawArgument().x = mapOf("a" to listOf("b")) }
// CASE: out projection
// REJECT: Nothing
fun set(n: Narrow<out Number>) { n.x = 2.5 }
fun main() { set(Narrow<Int>()) }
// CASE: star projection
// REJECT: Nothing
fun set(n: Narrow<*>) { n.x = 2.5 }
fun main() { set(Narrow<Int>()) }
// CASE: list of a projection
// REJECT: Nothing
fun set(n: Lists<out Number>) { n.x = listOf(1) }
fun main() { set(Lists<Int>()) }
// CASE: Kotlin getter
// REJECT: Nothing
class Own<T> : Wide<T>() { override fun getX(): T = TODO() }
fun set(n: Own<out Number>) { n.x = 2.5 }
fun main() { set(Own<Int>()) }
