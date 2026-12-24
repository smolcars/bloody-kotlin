public class Player<T extends Player.Track> {
    public interface Track {}
    public interface Callback<R> { void got(R r); }
    public static <U> void observe(Callback<U> callback) {}
    public Player(T source, Callback<Player<T>> callback) { callback.got(this); }
}
