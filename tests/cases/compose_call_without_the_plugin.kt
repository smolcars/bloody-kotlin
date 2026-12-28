// LIBRARY PLUGIN: compose
// WITH: KC_COMPOSE_CP
// OPTIONS: -Xrender-internal-diagnostic-names
// FILE: lib/lib.kt
package lib

import androidx.compose.runtime.Composable

@Composable fun Text(text: String) {}
fun drive(steps: List<() -> Unit>, content: @Composable () -> Unit) {}
// FILE: Main.kt
// CASE: function
// UNSUPPORTED: 'Text' is @Composable: compile with -compose
fun f() { lib.Text("t") }
// CASE: lambda
// UNSUPPORTED: composable lambdas need -compose
// UNSUPPORTED: type mismatch: inferred type is () -> Unit but @Composable () -> Unit was expected
fun f() = lib.drive(listOf()) {}
