// REJECT: protected function call from public-API inline function is prohibited: 'getSecret'
// FILE: view/View.java
package view;
public class View {
    protected String getSecret() { return "secret"; }
}
// FILE: Main.kt
class Panel : view.View() {
    inline fun show() = secret
}

fun main() {
    println(Panel().show())
}
