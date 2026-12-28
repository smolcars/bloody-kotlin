// PLUGIN: metro
// OPTIONS: -P $METRO:interop-include-dagger-annotations=true
// WITH: KC_METRO_INTEROP_CP
// PRINTS: 10 java:5 5
// FILE: lib/jm/JMod.java
package jm;
import dagger.Module; import dagger.Provides; import javax.inject.Inject; import javax.inject.Named;
@Module public final class JMod {
@Provides @Named("j") public static String j(Dep d) { return "java:" + d.n; }
public static final class Dep { public final int n; @Inject public Dep(Integer n) { this.n = n; } }
}
// FILE: lib/Unused.kt
package lib

class Unused
// FILE: Main.kt
package app

import dagger.*
import javax.inject.*
@Module object Inner { @Provides fun i(): Int = 5 }
@Module(includes = [Inner::class, jm.JMod::class]) object Outer { @Provides fun l(i: Int): Long = i * 2L }
@Component(modules = [Outer::class]) interface G { val l: Long
@Named("j") fun j(): String
val d: jm.JMod.Dep }
fun main() { val g = dev.zacsweers.metro.createGraph<G>(); println("${g.l} ${g.j()} ${g.d.n}") }
