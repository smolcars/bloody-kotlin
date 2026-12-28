// An Array<in T> may hold anything.
// REJECT: return type of 'a'
class K : j.S() { override fun a(): Array<in String> = arrayOf("a") }
fun main() {}
// FILE: lib/j/S.java
package j;
public abstract class S { public abstract String[] a(); }
// FILE: lib/Lib.kt
package lib
class Lib
