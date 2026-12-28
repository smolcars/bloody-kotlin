// The second set doesn't take an Int: its E would have to be an Expression.

open class Expression<T>
class Column<T>(val name: String) : Expression<T>()
class Query<T>
class EntityID<T : Any>(val v: T)

class Row {
    operator fun <S> set(c: Column<S>, v: S) = println("${c.name} ${v?.let { it::class.simpleName }}")
    @JvmName("setE") operator fun <T, S : T, E : Expression<S>> set(c: Column<T>, e: E) = println("${c.name} expression")
    operator fun <S> set(c: Column<S>, q: Query<*>) = println("${c.name} query")
}
@JvmName("setId") operator fun <S : Any> Row.set(c: Column<EntityID<S>>, v: S) = this.set(c, EntityID(v))

fun main() {
    val r = Row()
    r[Column<Int>("int")] = 5
    r[Column<Long>("long")] = 5
    r[Column<Long?>("nullable")] = 5
    r[Column<Int>("int")] = Column<Int>("other")
    r[Column<Int>("int")] = Query<String>()
    r[Column<EntityID<Int>>("id")] = 5
}
