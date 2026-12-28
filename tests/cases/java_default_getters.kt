// FILE: lib/Meter.kt
interface Meter {
    val timestamp: Long
    val samples: List<String>
}
// FILE: lib/Defaults.java
import java.util.List;
public interface Defaults extends Meter {
    default long getTimestamp() { return 13L; }
    default List<String> getSamples() { return List.of("sample"); }

    interface Required extends Defaults {
        long getTimestamp();
    }
}
// FILE: Main.kt
// CASE: read
class Reader : Defaults
fun main() {
    val meter: Meter = Reader()
    check(meter.timestamp == 13L)
    check(meter.samples.single() == "sample")
}
// CASE: abstract again
// REJECT: does not implement abstract member
class Incomplete : Defaults.Required
