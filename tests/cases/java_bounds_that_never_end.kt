// CASE: of sources
// MESSAGES: -Xrender-internal-diagnostic-names
// FILE: A.java
public class A<T extends A> {}
// FILE: D.java
public interface D<W> {}
// FILE: Q.java
public interface Q<Z1, Z2> {}
// FILE: C.java
public interface C<X> extends D<P<X,X>> {}
// FILE: P.java
public interface P<Y1, Y2> extends Q<C<Y1>, C<D<Y2>>> {}
// FILE: bounds.kt
class B<S : A<*>>
interface P1<YY1, YY2> : P<YY1, YY2>
class E<S : D<*>>
interface P2<YY1> : D<YY1>
@Suppress("FINITE_BOUNDS_VIOLATION_IN_JAVA")
class B2<S : A<*>>
@Suppress("EXPANSIVE_INHERITANCE_IN_JAVA")
interface P3<YY1, YY2> : P<YY1, YY2>
// CASE: of the class path
// MESSAGES: -Xrender-internal-diagnostic-names
// FILE: lib/A.java
public class A<T extends A> {}
// FILE: lib/D.java
public interface D<W> {}
// FILE: lib/Q.java
public interface Q<Z1, Z2> {}
// FILE: lib/C.java
public interface C<X> extends D<P<X,X>> {}
// FILE: lib/P.java
public interface P<Y1, Y2> extends Q<C<Y1>, C<D<Y2>>> {}
// FILE: bounds.kt
class B<S : A<*>>
interface P1<YY1, YY2> : P<YY1, YY2>
class E<S : D<*>>
interface P2<YY1> : D<YY1>
@Suppress("FINITE_BOUNDS_VIOLATION_IN_JAVA")
class B2<S : A<*>>
@Suppress("EXPANSIVE_INHERITANCE_IN_JAVA")
interface P3<YY1, YY2> : P<YY1, YY2>
