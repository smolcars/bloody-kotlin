// CASE: still accepted
// NAMES:
// FILE: TestAnn.java
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface TestAnn {
    String message();
}
// FILE: Main.kt
typealias MyAlias = TestAnn
typealias MyAlias2 = MyAlias

class A {
    @get:TestAnn("message")
    val x: Int = 10
    fun test() = TestAnn("message")
    @setparam:TestAnn("m") @set:TestAnn("m") var y: Int = 1
    @get:[TestAnn("m")] val w = 1
    @get:TestAnn(message = "m") val v = 1
}
@MyAlias("message")
class B(@param:MyAlias("a") val p: Int) {
    @get:MyAlias("message")
    val x: Int = 10
    fun test() = MyAlias("message")
    @MyAlias2("m") fun g2() {}
    fun h(@MyAlias("m") q: Int) = @MyAlias("m") 1
    val k = MyAlias2("m")
    @property:MyAlias("b") @field:MyAlias("c") val z: Int = 10
}
// CASE: refused
// NAMES:
// FILE: TestAnn.java
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface TestAnn {
    String message();
}
// FILE: Main.kt
@TestAnn("m")
class C {
    @property:TestAnn("m") @field:TestAnn("m") val x = 1
    var z: Int = 1
        @TestAnn("m") get
        set(@TestAnn("m") v) {}
}
class D(@param:TestAnn("m") val p: Int)
