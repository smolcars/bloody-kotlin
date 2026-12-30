import kotlin.reflect.KProperty

interface I { fun f(): Int = 7 }
class D { operator fun getValue(t: Any?, p: KProperty<*>) = "prop:${p.name}" }

class PrivateBesideConst {
    private val x = 1
    fun read() = "$x:${PrivateBesideConst.x}"
    companion object { const val x = 2 }
}

class PublicBesideJvmField {
    val x = 10
    fun read() = "$x:${PublicBesideJvmField.x}"
    companion object { @JvmField val x = 20 }
}

open class ProtectedBesideConst {
    protected val x = 3
    fun read() = "$x:${ProtectedBesideConst.x}"
    companion object { const val x = 4 }
}

class SubProtected : ProtectedBesideConst() {
    fun subRead() = x
}

object ObjInstance {
    val INSTANCE = this
    val tag = "ok"
}

class Outer {
    val outerVal = "out"
    inner class Inner {
        val `this$0` = "prop"
        fun check() = "${`this$0`}:$outerVal"
    }
    inner class InnerJvmField {
        @JvmField val `this$0` = "jf"
        fun check() = "${`this$0`}:$outerVal"
    }
}

class Deleg(i: I) : I by i {
    val `$$delegate_0` = "del"
    fun check() = "${`$$delegate_0`}:${f()}"
}

class DelegByProp(val x: I) : I by x {
    fun check() = "${x.f()}:${f()}:${DelegByProp.x}"
    companion object { const val x = 99 }
}

class DelegProp {
    val `$$delegatedProperties` = "dp"
    val p: String by D()
    fun check() = "${`$$delegatedProperties`}:$p"
}

@JvmInline value class ValueBesideConst(val x: Int) {
    fun read() = "$x:${ValueBesideConst.x}"
    companion object { const val x = 42 }
}

fun main() {
    println(PrivateBesideConst().read())
    println(PublicBesideJvmField().read())
    println(ProtectedBesideConst().read())
    println(SubProtected().subRead())
    println("${ObjInstance.INSTANCE === ObjInstance}:${ObjInstance.tag}")
    println(Outer().Inner().check())
    val jf = Outer().InnerJvmField()
    println("${jf.`this$0`}:${jf.check()}")
    println(Deleg(object : I {}).check())
    println(DelegByProp(object : I {}).check())
    println(DelegProp().check())
    val v: Any = ValueBesideConst(5)
    println("${(v as ValueBesideConst).read()}:$v")
}
