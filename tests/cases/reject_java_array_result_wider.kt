// An array of a supertype does not fit.
// REJECT: return type of 'a'
class K : j.S() { override fun a(): Array<out CharSequence> = arrayOf("a") }
fun main() {}
// FILE: lib/j/S.java
package j;
public abstract class S { public abstract String[] a(); }
// FILE: lib/Lib.kt
package lib
class Lib
