// FILE: lib/Events.java
public class Events {
    public static class Callback {
        public @interface Reason {}
        public void dismissed(@Reason int reason) {}
    }
    public static class Spacer { public static final int ALIGN = 3; }
    public static class Span extends Spacer {
        public final int pos;
        public Span(int pos) { this.pos = pos; }
    }
    public static class Signal<T> {
        private T stored;
        public T getValue() {return stored;}
        public void setValue(T value) { stored=value; }
    }
}
// FILE: Main.kt
// CASE: listeners
fun main() {
    var answer = 0
    val callback = object : Events.Callback() {
        override fun dismissed(@Reason reason: Int) { answer = reason }
    }
    callback.dismissed(42)
    check(answer == 42)
}
// CASE: static initializer
class Layout : Events.Span(ALIGN)
fun main() { check(Layout().pos == 3) }
// CASE: signal
class Change<T> : Events.Signal<T>() {
    var seen = false
    override fun setValue(t: T?) {
        seen = true
        super.setValue(t)
    }
    fun clear() { value = null }
}
fun main() {
    val obj = Change<String>()
    obj.clear()
    check(obj.seen && obj.value == null)
}
