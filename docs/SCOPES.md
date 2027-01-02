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

[compiler/scopes](../compiler/scopes) takes plain values. Only the optional
log calls it. For a member lookup the log supplies the name, declarations
grouped by owner and immediate supertype scopes of the receiver in order.
A substituted view can have its own symbol in a particular scope. It must
also retain the original declaration, the type arguments and the scope it
came from. Step 1 handles unsubstituted scopes only.

For local and package lookup the inputs are the declarations at each place,
the file's imports and aliases, and the package contents. Java lookup also
needs the original method names, descriptors, flags and enhanced types.
An unavailable list and a complete empty list have different meanings.
Only the latter lets a search conclude that the name is absent.

The log runs the same function-call entry twice with types. The existing
run keeps its candidate lists. The second run uses the new scopes where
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
class substitution, delegation, synthesized members, enum entries or plugin
generation could change it. In particular, `FirTrivialEnumEntryScope`
delegates direct override links to the enum class without an extra step.
`FirGeneratedClassDeclaredMemberScope` can supply the whole declared scope
of a generated class or supplement the declarations of a source class.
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

## Step 2. A second typed search

For every row of `$KC_RESOLVE_LOG.typed` there is a row in
`$KC_RESOLVE_LOG.scopes`, in the same order. The tag is `scopes`. Columns
2 through 6 still identify the call and the compiler's choice. Columns
7 through 11 give the new search's result, detail, candidates, position
and [marks](RESOLVE.md#the-log-and-the-two-scores). The two searches share
the mark from the fit measurement. Each also marks its own approximations.

Column 12 counts distinct function lists the tower asked for. A list
counts once even if the search tried several extension receivers. The two
sides of a smart cast count separately. An empty list counts too. All
counts are zero if the drive stopped before asking for functions.

| Count | Source |
| --- | --- |
| `kotlin` | A complete answer from `compiler/scopes` |
| `old-member` | The old member list because the receiver, declarations or super scopes weren't supported or complete |
| `old-equality` | The old member list because an override needed a type comparison the log couldn't prove |
| `old-scope` | The old local, static, import or package list |

The [member adapter](../compiler/check/resolve_log_scopes.blood) follows
`FirDeclaredMemberScopeProvider.kt`, `FirClassDeclaredMemberScope.kt` and
`FirKotlinScopeProvider.kt`. For a name it walks the source declarations
in order, matching each symbol to the next entry in `methods` or
`ext_methods`. It checks the immediate supertype list against the tree,
superclass and interfaces. The implicit JVM root can contribute only
`Any`'s three function names on this path. Those names stay with the
old lists. Each class has one lookup per call, shared across receivers.
The adapter supplies equality for simple resolved types on demand in
the order of `FirStandardOverrideChecker.kt`. It checks nested type
arguments for unloaded classes before handing a signature to the search.

The [drive](../compiler/check/resolve_log_scopes_drive.blood) follows
`TowerLevels.kt` and uses the same `FirCallResolver.kt` entry as the typed
control. A new list replaces one side of one receiver on a copy of the
tower. Only that list loses the old partial and uncertain checks. The
resolver still supplies the dispatch receiver, side of the cast and given
extension receiver for each candidate. For the choice between members,
the log follows the direct links from the originating scope, as in
`FirTypeScope.kt` and `FirOverrideUtils.kt`. A missing link or scope
leaves that question unanswered. A copy of the compiler's choice with a
different signature can't supply the parameters or the argument map of
a new candidate. If two consulted lists need different copies of a new
member under one symbol, the drive reports `unknown` with `scope-symbol`.

### Limits

shortcut: use regular Kotlin source classes and interfaces without type
parameters, until the later steps supply intersection, substitution, JVM
and generated scopes. Keep the old lists for library classes even if
loaded, since the loader can omit private declarations. Decline generated
classes, plugin runs, enum entries, delegated classes and classes with
special member synthesis. Also decline annotated functions whose names
`FirPlatformDeclarationFilter` checks. No new lookup loads a class.

shortcut: keep the typed adapter's checks and its limits on the answers
until the corresponding facts are available. They include the original
tower shape, calls through values, named arguments needing override facts,
missing smart casts, visibility and the inference contest. In particular,
the fit measurement can't order SAM conversions across a smart cast. An
`unknown` after a complete lookup needn't mean a missing function. The
shared checks still read the library and the final checked arguments.
The scopes drive has its own solver, override table, class shapes and
program type caches. As in the typed control, shared library and symbol
reads can fill lazy facts. Compare fresh processes for each program.

### Evidence

The [log tests](../compiler/check/resolve_log_scopes_tests.blood) include
the two opposing SAM calls from #630. With a lambda literal, Kotlin 2.5.0
prints `A`. The compiler prints `B` and the typed control stops at
`list-unsure`. The new search picks `A.m(Sub)`. With a function value
and a smart cast, Kotlin prints `B` and the compiler prints `A`. The
new search gets both lists and stops at `choice` with `cast-both`.

The [member tests](../compiler/check/resolve_log_scopes_members_tests.blood)
check that the scope restores a dropped private base, preserves declaration
order across both tables and keeps the old list on incomplete input.
All 187 log tests, 21 scope tests and 425 resolver tests passed. On 18
sample programs, including two split across files, all four original
logs matched the base byte for byte. The class files, diagnostics and
exit statuses matched the base with the log both off and on. The 119
rows had the same call identifiers in both drives. Of these, 41 used
at least one new list. All 95 previous `same` answers stayed `same`.

## First comparison in the log

Compare the same calls and faulty places as in the
[first report](https://github.com/smolcars/bloody-kotlin/issues/1374#issuecomment-8301309145).
Keep marked answers separate. Check each call that previously agreed and
now gives a different result, an error or no answer. Agreement on programs
that compile does not establish which function Kotlin calls on a known fault.
