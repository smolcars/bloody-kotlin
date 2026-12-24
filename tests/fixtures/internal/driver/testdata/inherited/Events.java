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
