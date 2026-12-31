# Third-party notices

## Kotlin and IntelliJ Platform

The package `psi` follows source code from the Kotlin compiler 2.5.0
(https://github.com/JetBrains/kotlin) and the IntelliJ Platform
(https://github.com/JetBrains/intellij-community), both Copyright JetBrains
s.r.o. and contributors, licensed under the Apache License, Version 2.0 (see
[LICENSE](LICENSE)), so that its trees are the same. It started as a
translation of kc's Go files and was written again in Blood. The Kotlin
sources are under `compiler/psi/parser/src`, `compiler/psi/psi-api/src` and
`compiler/psi/psi-impl/src` in the Kotlin repository:

| Files in `compiler/psi` | Follow |
|---|---|
| `lexer.blood` | `org.jetbrains.kotlin.lexer` (`Kotlin.flex`, `KtTokens`) |
| `kind.blood` | names of elements and tokens from `KtNodeTypes`, `KtTokens`, `KDocTokens` |
| `parser.blood`, `events.blood`, `attempts.blood` | `com.intellij.lang.impl.PsiBuilderImpl`, `org.jetbrains.kotlin.parsing.SemanticWhitespaceAwarePsiBuilderImpl`, `TruncatedSemanticWhitespaceAwarePsiBuilder` |
| `tree.blood`, `binders.blood` | `PsiBuilderImpl` (whitespace balancing, tree building), `org.jetbrains.kotlin.parsing.KotlinWhitespaceAndCommentsBinders`, `com.intellij.lang.WhitespacesBinders` |
| `recovery.blood` | `org.jetbrains.kotlin.parsing.AbstractKotlinParsing` |
| `files.blood`, `declarations.blood`, `modifiers.blood`, `parameters.blood`, `properties.blood`, `type_refs.blood` | `org.jetbrains.kotlin.parsing.KotlinParsing` |
| `expressions.blood`, `statements.blood`, `control_flow.blood` | `org.jetbrains.kotlin.parsing.KotlinExpressionParsing`, `org.jetbrains.kotlin.lang.BinaryOperationPrecedence`, `org.jetbrains.kotlin.psi.stubs.elements.KtTokenSets` |

`compiler/check/supertype_order.blood` follows
`compiler/fir/resolve/src/org/jetbrains/kotlin/fir/resolve/transformers/FirSupertypesResolution.kt`
of the same Kotlin compiler (`FirSupertypeResolverVisitor`,
`SupertypeComputationSession`), under the same terms, so that it reports
cycles of supertypes in the same places. It was written in Blood.
