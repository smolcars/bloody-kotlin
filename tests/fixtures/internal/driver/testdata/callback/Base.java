public abstract class Base implements Sink {
    public String send(String[] names) { return names[0]; }

    public static abstract class Partial implements Sink {
        public String send(Integer[] ids) { return "other"; }
    }
}
