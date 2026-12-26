// FILE: list/ViewHolder.java
package list;
public abstract class ViewHolder {
    public final String itemView;
    public String tag = "none";
    protected String hidden = "hidden";
    public ViewHolder(String itemView) { this.itemView = itemView; }
    protected static class Scroll { public String offset = "0"; public Scroll() {} }
}
// FILE: list/MappingViewHolder.java
package list;
public abstract class MappingViewHolder<M> extends ViewHolder {
    protected final String context;
    public MappingViewHolder(String itemView) { super(itemView); context = itemView; }
}
// FILE: Main.kt
import list.MappingViewHolder
import list.ViewHolder

// A public field of a Java class read in an inline function: not a
// protected one, which its copies couldn't read.
class Factory {
    inline fun <reified R : Any> mapping(crossinline create: (String) -> MappingViewHolder<R>): (String) -> String = { parent ->
        val holder = create(parent)
        holder.tag = R::class.java.simpleName
        "${holder.itemView} ${holder.tag}"
    }

    inline fun safe(holder: ViewHolder?) = holder?.itemView

    // Protected members are for other inline functions than public ones.
    internal inline fun length(holder: ViewHolder) = holder.itemView.length
}

open class TextHolder(text: String) : MappingViewHolder<Int>(text) {
    inline fun own() = itemView + tag
    inline fun reference() = ::itemView
    inline fun offset() = Scroll().offset
    protected inline fun protectedOnes() = hidden + context
    fun all() = protectedOnes()
}

fun main() {
    println(Factory().mapping<Int> { TextHolder(it) }("view"))
    println(Factory().safe(TextHolder("safe")))
    println(Factory().safe(null))
    println(Factory().length(TextHolder("four")))
    val holder = TextHolder("own")
    println(holder.own())
    println(holder.reference().get())
    println(holder.offset())
    println(holder.all())
}
