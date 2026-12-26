// MESSAGES: -Xreturn-value-checker=check
// A Java getter that overrides a Kotlin property makes it a property whose value must be
// used if its class says so or the overridden property's must, whatever the getter says.
// FILE: Kotlin.kt
@MustUseReturnValues interface Must { val p: String }
interface Plain { val p: String }
// FILE: com/google/errorprone/annotations/CheckReturnValue.java
package com.google.errorprone.annotations;
public @interface CheckReturnValue {}
// FILE: Overriding.java
public interface Overriding extends Plain, Must { String getP(); }
// FILE: Ignoring.java
public interface Ignoring extends Must { @kotlin.IgnorableReturnValue String getP(); }
// FILE: Below.java
public interface Below extends Ignoring { String getP(); }
// FILE: Marked.java
@kotlin.MustUseReturnValues public interface Marked extends Plain { String getP(); }
// FILE: Unmarked.java
public interface Unmarked extends Plain { @com.google.errorprone.annotations.CheckReturnValue String getP(); }
// FILE: Unrelated.java
public interface Unrelated { @com.google.errorprone.annotations.CheckReturnValue String getP(); }
// FILE: Quiet.java
public interface Quiet { @kotlin.IgnorableReturnValue String getP(); }
// FILE: Joining.java
public interface Joining extends Plain, Unrelated {}
// FILE: Losing.java
public interface Losing extends Must, Quiet {}
// FILE: Main.kt
interface OfMarked : Marked { override val p: String }
interface OfUnmarked : Unmarked { override val p: String }
@MustUseReturnValues interface OfLosing : Losing { override val p: String }
fun overriding(j: Overriding) { j.p }
fun ignoring(j: Ignoring) { j.p }
fun below(j: Below?) { j?.p }
fun marked(j: Marked) { j.p }
fun ofMarked(j: OfMarked) { j.p }
fun Marked.implicit() { p }
fun unmarked(j: Unmarked) { j.p }
fun ofUnmarked(j: OfUnmarked) { j.p }
fun joining(j: Joining) { j.p }
fun losing(j: Losing) { j.p }
