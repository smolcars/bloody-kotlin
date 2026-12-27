// REJECT: class I1 is not public
// A star import finds a Java class of another package that isn't public.
// FILE: example/I0.kt
package example
interface I0
// FILE: example/I1.java
package example;
interface I1 {}
// FILE: Main.kt
import example.*

class K : I0, I1
