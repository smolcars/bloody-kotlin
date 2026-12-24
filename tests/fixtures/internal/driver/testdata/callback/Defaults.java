import java.util.List;
public interface Defaults extends Meter {
    default long getTimestamp() { return 13L; }
    default List<String> getSamples() { return List.of("sample"); }

    interface Required extends Defaults {
        long getTimestamp();
    }
}
