# Finding functions for a call

[Issue 1388](https://github.com/smolcars/bloody-kotlin/issues/1388) tracks a second
measurement beside [the typed log](RESOLVE.md#the-log-and-the-two-scores).
The compiler keeps its current lookup and overload resolution.

A tower level can only choose among declarations it receives. For example,
consider a subclass B with `m(Base)` and a superclass A with `m(Sub)`, where
`Sub` and `Base` are functional interfaces and `Sub` extends `Base`. Both
overloads belong in the list for `B().m {}`. Changing the subclass
parameter to `Sub` and overriding the superclass method leaves one candidate.
The scope needs the declarations and their types before the compiler has
combined methods by JVM signature.

## Boundary

[compiler/scopes](../compiler/scopes) takes plain values. No compiler code
calls it yet. For a member lookup the log will supply the name, declarations
grouped by owner and immediate supertype scopes of the receiver in order.
A substituted view can have its own symbol in a particular scope. It must
also retain the original declaration, the type arguments and the scope it
came from. Step 1 handles unsubstituted scopes only.

For local and package lookup the inputs are the declarations at each place,
the file's imports and aliases, and the package contents. Java lookup also
needs the original method names, descriptors, flags and enhanced types.
An unavailable list and a complete empty list have different meanings.
Only the latter lets a search conclude that the name is absent.

The log will run the same function-call entry twice with types. The existing
run keeps its candidate lists. The second run will use the new scopes where
they have enough facts. Its answers go in a separate file. Neither result
may affect the compiler's choice, messages, exit status or class files.

## Step 1. Kotlin member functions

For one name, work from the supertypes down to the class of the receiver.
Keep a table of symbols and their owners and a separate table of results
by scope and name. Give each `ClassScope` its own `ScopeId` and two lists.

- `declarations` holds the class's own declarations in order, before any
  merging by JVM signature. `declared_functions(name)` selects named functions
  including overloads, extensions and statics. Constructors and non-functions
  have separate tags.
- `super_scopes` holds the `Lookup` for this name from every immediate
  supertype, including interfaces. Keep even the empty scopes. For both lists
  `Some([])` means known empty and `None` means unavailable.

`functions(name, types)` returns `Lookup.Complete` or `Lookup.Incomplete`.
It takes declared instance functions first. A super scope contributes if
it has any functions for this name. With one contributor each function
gives a single result. The scope appends the ones no declaration overrides,
in order. Private functions stay in this list on the unsubstituted path.
Visibility at the call and the choice among overloads belong to the resolver.

Each `Member` has its function and the direct overrides in this scope.
If B overrides A's function, B's link gives A's symbol and scope. If C
inherits that override unchanged, C's result keeps B's symbol and links to
that same symbol in B's scope. Follow the pair there to reach A.

### Override checks and type facts

K2 checks value parameter count, rejects a base hidden to overcome a signature
clash, then checks type parameter counts, symbols and bounds. It rejects
private bases before comparing context parameter count, extension receiver,
context parameter types and value parameter types, in that order. The check
doesn't read the return type or the `override` modifier.

Use stable `TypeId`s for the caller's resolved type references. For functions
without type parameters, `TypeFacts { canonical: true }` suffices if two ids
are equal exactly when K2 considers those types equal. Otherwise leave
`canonical` false. A missing comparison returns `Incomplete.NeedEquality`.
Supply a consistent `TypeEquality` for that question and retry the same
class, or leave the lookup incomplete.

The question identifies the candidate and base symbols, two types and
the comparison. Map the candidate's function type parameters to the base's
by position and apply the substitution to both sides. Generic functions
always need explicit facts for comparisons, even with canonical ids.

| Comparison | Equality to supply from Kotlin 2.5.0 |
| --- | --- |
| `Parameter` | `FirStandardOverrideChecker.isEqualTypes` on type references, including the qualifier check for two error references and the language setting for definitely non-null and flexible types |
| `Bound` | `AbstractTypeChecker.equalTypes` with its defaults on the corresponding resolved bounds |
| `AgainstBaseBound`, `AgainstCandidateBound` | `isEqualTypes` on cone types. The right operand is the indicated bound after one substitution, so substitute it again when comparing. |

On a mismatched pair of bounds the package searches the candidate's bounds
for the base bound, then the base's for the candidate bound. Supply all bounds,
including implicit ones, in K2 order. Function type parameter substitution in
this check creates no new member symbol.

### Limits and evidence

Only pass facts known to hold, including values left at their defaults.
Use `Declaration.Unsupported` for a declaration that could affect the name
but can't be described. Pass `Lookup.Incomplete(.Unsupported)` for an
unsupported super scope. Decline the lookup if Java rules, platform filtering,
class substitution, delegation or synthesized members could change it.
Missing lists, a super lookup of a different name and incomplete super
results all prevent a complete answer.

shortcut: two or more contributing scopes give `Incomplete.Intersection`
even for distinct overloads or a shared symbol, until step 3 of
[issue 1388](https://github.com/smolcars/bloody-kotlin/issues/1388) adds grouping.

The files follow Kotlin 2.5.0 at `9e595e8c` under
`compiler/fir/{providers,tree}/src/org/jetbrains/kotlin/fir/scopes`.

| Blood | K2 sources and decisions |
| --- | --- |
| [declared](../compiler/scopes/declared.blood) | `FirScope.kt`, `FirDeclaredMemberScopeProvider.kt`, `FirClassDeclaredMemberScope.kt` for regular declarations and lookup by name |
| [use_site](../compiler/scopes/use_site.blood) | `FirKotlinScopeProvider.kt`, `FirClassUseSiteMemberScope.kt`, `AbstractFirUseSiteMemberScope.kt`, `AbstractFirOverrideScope.kt` for collection and suppression, `FirTypeIntersectionScopeContext.kt` for the empty and single-scope paths, `FirTypeScope.kt` for links |
| [overrides](../compiler/scopes/overrides.blood) | `FirOverrideChecker.kt`, `FirAbstractOverrideChecker.kt`, `FirStandardOverrideChecker.kt` for the function check and the type comparisons it needs |

Kotlin/JVM 2.5.0 printed `A` for the SAM call on B above and `override`
through an A reference after an override further down the chain. It accepted
reordered bounds and reported `NOTHING_TO_OVERRIDE` for changed bounds,
receivers, contexts and private bases. The [declaration](../compiler/scopes/declared_tests.blood),
[use-site](../compiler/scopes/use_site_tests.blood) and
[override](../compiler/scopes/overrides_tests.blood) tests include the
programs and outcomes. List order, links and comparison order come from
K2's code. The 21 package tests, check and lint passed.

## First comparison in the log

Compare the same calls and faulty places as in the
[first report](https://github.com/smolcars/bloody-kotlin/issues/1374#issuecomment-8301309145).
Keep marked answers separate. Check each call that previously agreed and
now gives a different result, an error or no answer. Agreement on programs
that compile does not establish which function Kotlin calls on a known fault.
