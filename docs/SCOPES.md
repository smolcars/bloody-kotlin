# Finding functions for a call

[Issue 1388](https://github.com/smolcars/bloody-kotlin/issues/1388) tracks a second
measurement beside [the typed log](RESOLVE.md#the-log-and-the-two-scores).
The compiler keeps its current lookup and overload resolution.

A tower level can only choose among declarations it receives. For example,
consider a subclass with `m(Base)` and a superclass with `m(Sub)`, where
`Sub` extends `Base`. Both overloads belong in the list. Changing the subclass
parameter to `Sub` and overriding the superclass method leaves one candidate.
The scope needs the declarations and their types before the compiler has
combined methods by JVM signature.

## Boundary

The proposed `compiler/scopes` package takes plain values. For a member
lookup the log supplies the name, the receiver type, declarations grouped by
owner, and immediate supertypes in order. A declaration keeps its identity
when viewed through a different receiver. A substituted view also needs the
type arguments and the scope it came from. Type comparisons are facts the
caller supplies.

For local and package lookup the inputs are the declarations at each place,
the file's imports and aliases, and the package contents. Java lookup also
needs the original method names, descriptors, flags and enhanced types.
An unavailable list and a complete empty list have different meanings.
Only the latter lets a search conclude that the name is absent.

The log will run the same function-call entry twice with types. The existing
run keeps its candidate lists. The second run will use the new scopes where
they have enough facts. Its answers go in a separate file. Neither result
may affect the compiler's choice, messages, exit status or class files.

## First comparison

Start with Kotlin member functions. In Kotlin 2.5.0,
`FirClassDeclaredMemberScope.kt` separates functions from constructors and
variables. `AbstractFirUseSiteMemberScope.kt` collects declared instance
functions before inherited ones. `FirTypeIntersectionScopeContext.kt` groups
members by their contributing supertype scopes. If only one scope contributes
to this name, each of its functions gives a single result. A class may have
many other supertypes. `FirStandardOverrideChecker.kt` checks the parameter
types, including receivers and context parameters, when testing overrides.

Compare the same calls and faulty places as in the
[first report](https://github.com/smolcars/bloody-kotlin/issues/1374#issuecomment-8301309145).
Keep marked answers separate. Check each call that previously agreed and
now gives a different result, an error or no answer. Agreement on programs
that compile does not establish which function Kotlin calls on a known fault.
