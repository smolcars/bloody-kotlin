// A null from a generic Java method stored in a platform-typed value class over a non-null reference throws on member access.
@JvmInline value class Name(val s: String) {
    val extra: Int get() = 42
    var mutProp: String
        get() = s
        set(v) { println("set $v") }
    fun pub(): String = "pub"
    private fun priv(): String = "priv"
    fun callPriv(): String = priv()
    inline fun inl(): Int = 42
    operator fun plus(x: Int): Int = s.length + x
    operator fun plus(other: Name): String = s + other.s
    operator fun invoke(): String = "inv:$s"
    operator fun unaryMinus(): String = "-$s"
    operator fun not(): Boolean = s.isEmpty()
    operator fun compareTo(other: Name): Int = s.compareTo(other.s)
    operator fun contains(x: Int): Boolean = s.length == x
    override fun toString() = "Name($s)"
}
@JvmInline value class NName(val s: String?) {
    val extra: Int get() = 42
    fun pub(): String = "pub"
}
@JvmInline value class Size(val v: Int) {
    val extra: Int get() = 42
}

fun Name.extNonNull() = "extNN"
fun Name?.extNullable() = "extNull:$this"
val Name.extPropNN get() = "extPropNN"
val Name?.extPropNull get() = "extPropNull:$this"

fun step(label: String, f: () -> Any?) {
    val result = try { "${f()}" } catch (e: NullPointerException) { "NPE" }
    println("$label -> $result")
}

fun main() {
    step("store") { val name = J.get<Name>(); "ok" }
    step("typed store") { val name: Name = J.get<Name>(); "ok" }
    step("direct .s") { J.get<Name>().s }
    step("val .s") { val name = J.get<Name>(); name.s }
    step("val ?.s") { val name = J.get<Name>(); name?.s }
    step("val .extra") { val name = J.get<Name>(); name.extra }
    step("val .pub") { val name = J.get<Name>(); name.pub() }
    step("val .callPriv") { val name = J.get<Name>(); name.callPriv() }
    step("val .toString") { val name = J.get<Name>(); name.toString() }
    step("val .hashCode") { val name = J.get<Name>(); name.hashCode() }
    step("val .equals") { val name = J.get<Name>(); name.equals(Name("a")) }
    step("val ==") { val name = J.get<Name>(); name == Name("a") }
    step("val .extNonNull") { val name = J.get<Name>(); name.extNonNull() }
    step("val .extNullable") { val name = J.get<Name>(); name.extNullable() }
    step("val .extPropNN") { val name = J.get<Name>(); name.extPropNN }
    step("val .extPropNull") { val name = J.get<Name>(); name.extPropNull }
    step("val .mutProp set") { val name = J.get<Name>(); name.mutProp = "x"; "ok" }
    step("val .s as String?") { val name = J.get<Name>(); val s: String? = name.s; s }
    step("val .inl") { val name = J.get<Name>(); name.inl() }
    step("val + 1") { val name = J.get<Name>(); name + 1 }
    step("val + Name") { val name = J.get<Name>(); name + Name("a") }
    step("val ()") { val name = J.get<Name>(); name() }
    step("val -") { val name = J.get<Name>(); -name }
    step("val !") { val name = J.get<Name>(); !name }
    step("val <") { val name = J.get<Name>(); name < Name("a") }
    step("val in") { val name = J.get<Name>(); 1 in name }
    step("val tpl toString") { val name = J.get<Name>(); "x${name.toString()}" }
    step("val plus toString") { val name = J.get<Name>(); "x" + name.toString() }
    step("val single toString") { val name = J.get<Name>(); "${name.toString()}" }
    step("val tpl raw") { val name = J.get<Name>(); "x$name" }
    step("non-null .s") { val name = J.same(Name("hi")); name.s }
    step("non-null .inl") { val name = J.same(Name("hi")); name.inl() }
    step("non-null ops") { val name = J.same(Name("hi")); "${name + 1}:${name()}:${-name}:${!name}:${name < Name("z")}:${2 in name}:${"x${name.toString()}"}" }
    step("nname .s") { val n = J.get<NName>(); n.s }
    step("size .v") { val sz = J.get<Size>(); sz.v }
}
// FILE: J.java
public class J {
    public static <T> T get() { return null; }
    public static <T> T same(T x) { return x; }
}
