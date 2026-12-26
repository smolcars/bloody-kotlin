// REJECT: 17:14
// A Java method inherits whether its parameters can be null along every path
// to the interfaces above it: none takes a null that Root doesn't.
// FILE: j/Root.kt
package j

interface Root {
    fun take(value: String?, list: MutableList<String>)
    fun give(value: String)
}
// FILE: j/J1.java
package j;

public interface J1 extends Root { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J2.java
package j;

public interface J2 extends Root { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J3.java
package j;

public interface J3 extends J1, J2 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J4.java
package j;

public interface J4 extends J1, J2 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J5.java
package j;

public interface J5 extends J3, J4 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J6.java
package j;

public interface J6 extends J3, J4 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J7.java
package j;

public interface J7 extends J5, J6 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J8.java
package j;

public interface J8 extends J5, J6 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J9.java
package j;

public interface J9 extends J7, J8 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J10.java
package j;

public interface J10 extends J7, J8 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J11.java
package j;

public interface J11 extends J9, J10 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J12.java
package j;

public interface J12 extends J9, J10 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J13.java
package j;

public interface J13 extends J11, J12 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J14.java
package j;

public interface J14 extends J11, J12 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J15.java
package j;

public interface J15 extends J13, J14 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/J16.java
package j;

public interface J16 extends J13, J14 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: j/Top.java
package j;

public interface Top extends J15, J16 { void take(String value, java.util.List<String> list); void give(String value); void own(String value); }
// FILE: Main.kt
import j.Top

class Impl : Top {
    override fun take(value: String?, list: MutableList<String>) {
        list.add(value ?: "none")
        println(list)
    }

    override fun give(value: String) = println(value.length)
    override fun own(value: String?) = println(value)
}

fun use(top: Top, value: String?) {
    top.take(value, mutableListOf("first"))
    top.give(value)
    top.own(value)
}

fun main() {
    use(Impl(), null)
    use(Impl(), "given")
}
