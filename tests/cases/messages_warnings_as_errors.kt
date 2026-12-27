// MESSAGES: -Wextra -Werror
// Each warning is still printed when warnings are errors, and the program is refused.
package strict

fun nothing() {}

public class A { public final fun f(): Int = return 1 }

fun code(xs: List<Int>) {
    val _ = nothing(); fun one(): Int = return 1; ; println(xs.map { x -> one() })
}
