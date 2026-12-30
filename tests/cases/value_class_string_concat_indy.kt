// CASE: indy
// OPTIONS: -jvm-target 9
interface Named
@JvmInline value class Name(val s: String) : Named { override fun toString() = "Name:$s" }
@JvmInline value class NName(val s: String?) : Named { override fun toString() = "NName:$s" }
@JvmInline value class Size(val value: Double) : Named { override fun toString() = "Size:$value" }
@JvmInline value class BoxInt(val value: Int) : Named { override fun toString() = "BoxInt:$value" }
@JvmInline value class BoxAny(val value: Any?) : Named { override fun toString() = "BoxAny:$value" }

fun <T : Name> tName(t: T) = "x=$t"
fun <T : Name?> tNameNull(t: T) = "x=$t"
fun <T : NName> tNName(t: T) = "x=$t"
fun <T : Size> tSize(t: T) = "x=$t"
fun <T : Size> tSizeToString(t: T) = "x=${t.toString()}"
fun <T : Size> tSizeEmpty(t: T) = "" + t
fun <T : Size> tSizeSingle(t: T) = "$t"
fun <T : Size?> tSizeNull(t: T) = "x=$t"
fun <T : BoxInt> tInt(t: T) = "x=$t"
fun <T : BoxAny> tAny(t: T) = "x=$t"
fun <T : Named> tNamed(t: T) = "x=$t"
fun <T> tUnbounded(t: T) = "x=$t"
fun mkName(): Name = Name("m")
fun mkSize(): Size = Size(2.0)

fun main() {
    val name = Name("hi")
    val nn: Name? = Name("hi")
    val nnull: Name? = null
    val size = Size(1.0)
    val sn: Size? = Size(1.0)
    val snull: Size? = null
    val bi = BoxInt(7)
    val ba = BoxAny(99)
    val nname = NName("nhi")
    val nnameNull = NName(null)
    val a1: Any? = name
    val a2: Any = name
    val a3: Named = name

    println("direct n: x=$name")
    println("direct nn: x=$nn")
    println("direct nnull: x=$nnull")
    println("direct s: x=$size")
    println("direct sn: x=$sn")
    println("direct bi: x=$bi")
    println("direct ba: x=$ba")
    println("direct nname: x=$nname")
    println("direct nnameNull: x=$nnameNull")
    println("n as Any?: x=${name as Any?}")
    println("n as Any: x=${name as Any}")
    println("n as Named: x=${name as Named}")
    println("nn as Any?: x=${nn as Any?}")
    println("nnull as Any?: x=${nnull as Any?}")
    println("nnull as Named: x=${nnull as Named}")
    println("s as Any?: x=${size as Any?}")
    println("s as Any: x=${size as Any}")
    println("s as Named: x=${size as Named}")
    println("sn as Any?: x=${sn as Any?}")
    println("snull as Any?: x=${snull as Any?}")
    println("bi as Any?: x=${bi as Any?}")
    println("ba as Any?: x=${ba as Any?}")
    println("nname as Any?: x=${nname as Any?}")
    println("nnameNull as Any?: x=${nnameNull as Any?}")
    println("mkName as Any?: x=${mkName() as Any?}")
    println("mkSize as Any?: x=${mkSize() as Any?}")
    println("nested as: x=${(name as Any) as Any?}")
    println("toString on as: x=${(name as Any?).toString()}")
    println("as Name: x=${name as Name}")
    println("as Name?: x=${name as Name?}")
    println("roundtrip: x=${(name as Any?) as Name}")
    println("empty+as: " + ("" + (name as Any?)))
    println("single as: " + "${name as Any?}")
    println("val Any?: x=$a1")
    println("val Any: x=$a2")
    println("val Named: x=$a3")
    println("as? Any: x=${name as? Any}")
    println("bad cast: " + try { "x=${name as String}" } catch (e: ClassCastException) { "cce" })
    println("tName: ${tName(name)}")
    println("tNameNull: ${tNameNull(name)}")
    println("tNName: ${tNName(nname)}")
    println("tSize: ${tSize(size)}")
    println("tSizeToString: ${tSizeToString(size)}")
    println("tSizeEmpty: ${tSizeEmpty(size)}")
    println("tSizeSingle: ${tSizeSingle(size)}")
    println("tSizeNull: ${tSizeNull(size)}")
    println("tInt: ${tInt(bi)}")
    println("tAny: ${tAny(ba)}")
    println("tNamed: ${tNamed(name)}")
    println("tUnbounded: ${tUnbounded(name)}")
}

// CASE: builder18
// OPTIONS: -jvm-target 1.8
interface Named
@JvmInline value class Name(val s: String) : Named { override fun toString() = "Name:$s" }
@JvmInline value class Size(val value: Double) : Named { override fun toString() = "Size:$value" }
fun <T : Size> tSize(t: T) = "x=$t"
fun <T : Size> tSizeToString(t: T) = "x=${t.toString()}"
fun <T : Name> tName(t: T) = "x=$t"
fun main() {
    val name = Name("hi")
    val size = Size(1.0)
    println("x=${name as Any?}")
    println("x=${size as Any?}")
    println(tSize(size))
    println(tName(name))
}
