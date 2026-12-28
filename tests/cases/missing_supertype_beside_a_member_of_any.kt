// UNSUPPORTED: cannot access 'r.Missed' which is a supertype of 'l.Impl'
// kotlinc only needs the missing supertype for the class's other members.
// FILE: hidden/r.kt
package r

interface Missed { fun foo() = 1 }
// FILE: lib/l.kt
package l

class Impl : r.Missed
// FILE: Main.kt
fun f(i: l.Impl) = i.hashCode()
