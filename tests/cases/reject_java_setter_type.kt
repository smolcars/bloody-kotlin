// REJECT: type mismatch: inferred type is StringBuilder but String was expected
// The property has the type of the Java getter, which its setter doesn't widen.
// FILE: Text.java
public class Text implements HasText { CharSequence t = ""; public String getText() { return t.toString(); } public void setText(CharSequence s) { t = s; } }
// FILE: Main.kt
interface HasText { var text: CharSequence }
fun main() { val t = Text(); t.text = StringBuilder("a"); println(t.text) }
