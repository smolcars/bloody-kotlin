import org.jetbrains.annotations.Nullable;
public class Binding {
    @Nullable public final String first;
    @Nullable public final String second;
    public Binding(String first, String second) {this.first=first;this.second=second;}
    public static Binding inflate() {return new Binding("abc","ab");}
}
