import lib.First.*
import lib.Second.*
import lib.Third.*
val TOP = "top"
fun main() { println(twice(3)); println(CORE); println(TOP); println(PUB) }
// FILE: lib/First.java
package lib; public class First { static final String CORE = "first"; static String TOP = "field"; private static int P = 1; protected static int Q = 2; static void hidden() {} public static int twice(int a) { return a * 2; } }
// FILE: lib/Second.java
package lib; public class Second { public static final String CORE = "second"; public static int PUB = 3; }
// FILE: lib/Third.java
package lib; public class Third { static int PUB = 4; }
// FILE: lib/Kt.kt
package lib
class Kt
