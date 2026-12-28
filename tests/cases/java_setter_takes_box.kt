// A Java getter and setter are a property's if one has a primitive type and the other its box. Of two setters, the first is.
import l.*
fun a() { val j = J(); j.a = 2.0; println(j.a); j.a += 1.0; println(j.a); j.a++; println(j.a); val d: Double = j.a; println(d) }
fun b() { val j = J(); j.b = 2; println(j.b); j.b += 1; println(j.b); j.b++; println(j.b) }
fun f() { val j = J(); j.isF = true; println(j.isF) }
fun h() { val j = J(); j.h = 'x'; println(j.h); j.h++; println(j.h) }
fun k() { val j = J(); j.k = 2.0; println(j.k) }
fun m() { val j = J(); j.m = false; println(j.m) }
fun s() { J.setS(3.0); println(J.getS()) }
fun w() { with(J()) { a = 5.0; println(a) } }
fun x(j: J?) { j?.a = 6.0; println(j?.a); val p = J::getA; println(p(j!!)) }
class Sub : J() { fun go() { a = 7.0; println(a); super.a = 8.0; println(this.a) } }
fun first() { val n = N(); n.k = 2.0; println(n.k); n.l = 2.0; println(n.l); n.m = 2; println(n.m); n.n = 2; println(n.n) }
fun main() { a(); b(); f(); h(); k(); m(); s(); w(); x(J()); Sub().go(); first() }
// FILE: lib/l/J.java
package l;
import java.util.*;
public class J {
  private double a = 1; public double getA() { return a; } public void setA(Double v) { a = v == null ? -1 : v; }
  private Integer b = 1; public Integer getB() { return b; } public void setB(int v) { b = v; }
  private boolean f; public boolean isF() { return f; } public void setF(Boolean v) { f = v != null && v; }
  private char h = 'h'; public char getH() { return h; } public void setH(Character v) { h = v; }
  private double k = 1; public double getK() { return k; } public void setK(Double v) { k = v; } public void setK(double v) { k = v + 100; }
  private Boolean m = true; public Boolean getM() { return m; } public void setM(boolean v) { m = v; }
  private static double s = 1; public static double getS() { return s; } public static void setS(Double v) { s = v; }
}
// FILE: lib/l/N.java
package l;
public class N {
  private double k = 1; public double getK() { return k; } public void setK(Double v) { k = v; } public void setK(double v) { k = v + 100; }
  private double l = 1; public double getL() { return l; } public void setL(double v) { l = v + 100; } public void setL(Double v) { l = v; }
  private Integer m = 1; public Integer getM() { return m; } public void setM(Integer v) { m = v; } public void setM(int v) { m = v + 100; }
  private Integer n = 1; public Integer getN() { return n; } public void setN(int v) { n = v + 100; } public void setN(Integer v) { n = v; }
}
// FILE: lib/Lib.kt
package lib
class Lib
