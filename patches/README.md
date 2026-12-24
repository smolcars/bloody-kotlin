# Local kc patches

These changes to the [pinned Apache-2.0 compiler](../NOTICE.md) are
candidates for upstream discussion. Keep them local. Run
`python3 tools/apps/build_go.py` to apply the numbered series in filename
order to a separate checkout. The directory name records the expected
Git tree. Run the checks below from that directory with the
[compiler test prerequisites](../docs/BASELINES.md) available.

## 0001 · Delegated Compose properties

A temporary getter used to select bridges lacked the Compose parameters.
The resulting extra zero-argument getter could call itself. Carry over the
Compose calling convention. Check the existing delegated property and
a second property against JetBrains' JVM signatures on case-sensitive
storage with `go test -count=1 ./internal/driver -run '^TestCompose$'`.

## 0002 · Serialization of collections and literal names

The serializer for a declared `Collection<T>` needs that type at generated
call sites even though it decodes to a list. Escape dollar signs in serial
names when generating Kotlin. Check set input, missing and null fields,
generic elements and JSON round trips with
`go test -count=1 ./internal/driver -run '^TestSerialization$'`.

## 0003 and 0005 · Numbered inline scopes

Forward `-Xuse-inline-scopes-numbers` to the JVM backend and assign scope
numbers after local variable ranges are known. Replace dependency scope
numbers when inlining across modules. Compare the JVM local variable
tables with the reference for nested calls and both kinds of dependency
with `go test -count=1 ./internal/driver -run '^(TestNumberedInlineScopes|TestNumberedInlineLibrary|TestSMAP)$'`.

## 0004 · Metro plugin order

Forward repeated `-Xcompiler-plugin-order` arguments. Accept the two
orders the driver implements, Metro before Compose or serialization.
Reject other orders. Run `go test -count=1 ./cmd/kc -run '^TestOptionFlags$'`.

## 0006 · Calls in enclosing scopes

When the current declaration cannot take a call, check applicable
enclosing members, outer objects and imported Java static methods.
`TestEnclosingCalls` exercises all three paths.

## 0007 · Generic calls and conditional lambdas

Use the enclosing result for a conditional where one arm jumps. Postpone
lambda parameter inference through nullable generic parameters and
conditional branches. A generic call returning a functional interface
does not by itself convert a branch to that interface. Check
`TestBranchInference` and the diagnostics for KT-56409.

## 0008 · Stable aliases

A safe call can establish that an earlier receiver and its later stable
alias are non-null. Check the positive case and rejection of a mutable
property with `TestSafeCallAlias`.

## 0009 · Copied inline callbacks

A callback copied into a class must capture the values read by a local
function it calls. `TestCopiedLambdaLocalCall` uses a library built by
kotlinc, invokes the generated callback under full JVM verification and
checks that the right object changed at the right time.

Run the four groups with
`go test -count=1 ./internal/driver -run '^(TestEnclosingCalls|TestBranchInference|TestSafeCallAlias|TestCopiedLambdaLocalCall)$'`.

## 0010 · Functions and enums across modules

For a qualified call, include dependency functions from the same package.
Keep the source definition when the same signature appears twice. Resolve
an applicable package function ahead of a Java star import and respect
friend paths. Avoid replacing enum entries with nullable companion fields.

## 0011 · Lambda assignments and results

Retain stable smart casts when every captured assignment preserves them.
Distinguish an explicitly Unit-returning callback from a generic callback
whose enclosing call has an expected result containing Unit. Test both
rejected programs and warning locations.

## 0012 · Inlined enum operations and compound assignments

Specialize reified enum operations copied into callbacks while retaining
branch offsets. Keep a smart cast when a compound assignment mutates a
collection without reassigning the variable.

Run these checks with
`go test -count=1 ./internal/driver -run '^(TestFriendPackage|TestLambdaAssignments|TestGenericUnitArgument|TestSmartCastPlusAssign|TestInlineEnumCallbacks)$'`.

## 0013 · JVM results and strings

Give Result setters the name their callers use. A safe call to a local
extension must skip argument evaluation on null. Leave unused generic
suspend results boxed, except where a safe call needs a typed join.
Check both direct and safe calls with JVM verification enabled.

Keep UTF-16 units from escaped literals through concatenation,
constant evaluation and class-file emission. An isolated surrogate can
meet its other half at runtime. The existing class-file reader still
replaces isolated surrogates from dependencies. Check the source cases
with `go test -count=1 ./internal/jvmstring ./internal/driver -run '^(TestUnits|TestJvmResults)$'`.

## 0014 · Enum entry names

Use the serial names declared by entries of an enum without its own
generated serializer. Resolve their annotations in the declaring file.
Check both serialization directions and unnamed entries with
`go test -count=1 ./internal/driver -run '^TestSerialization$'`.

## 0015 · Parcel properties

Recognize the legacy Parcelize package, including sealed hierarchies.
Omit ignored properties, restore defaults in their original positions
and preserve the integer marker for empty payloads. Reject ignored
arguments without defaults. Check the wire format and the following
parcel with `go test -count=1 ./internal/driver -run '^TestParcelize$'`.

## 0016 · Imported members, factories and delegates

Use the object bound by a renamed import even when a local class has
the same short name. Keep the companion qualifier for class names.
Try applicable factory extensions when a nested constructor cannot
take the arguments. Check private accessor visibility independently
of field storage, and use the declared type of a mutable property for
a generic object factory that returns a read-write delegate.
Run `go test -count=1 ./internal/driver -run '^TestMemberCalls$'`.

## 0017 · Private types in inherited serialized properties

A subclass serializer may need a private serializable type nested in
an ancestor. Permit that use in generated code within the same package.
Check a JSON round trip and a rejected source access together with
`go test -count=1 ./internal/driver -run '^TestSerialization$/^private_nested_property$'`.

## 0018 · Java arrays and callback arguments

Keep the dimensions of Java arrays in method arguments and match an
override against invariant arrays. Accept a callback instance at a
flexible Java type argument while retaining the nullable parameter for
an inferred lambda. Reject a callback for a different class.
Run `go test -count=1 ./internal/driver -run '^TestJavaArrayAndCallbackParameters$|^TestErrors$/^javaNullForFlexibleParam$'`.

## 0019 · Integral lambda results

Use the constrained integral type for signed literals in a lambda and
its branches. Exercise both branches and check the unboxed result on
the JVM with `go test -count=1 ./internal/driver -run '^TestJvmResults$'`.

## 0020 · Raw Parcelize elements

Handle the nullable return type of Android's readValue when reading a
raw element into a collection of Any. Preserve each element's value
and runtime class. Check the heterogeneous round trip with
`go test -count=1 ./internal/driver -run '^TestParcelize$'`.

## 0021 · Import and extension priority

Allow importing a public function with the same name as a private
class. The constructor stays inaccessible. Reject an extension with
a concrete, unsatisfied upper bound during candidate selection so a
matching extension in a wider scope can win.
Run `go test -count=1 ./internal/driver -run '^TestExtensionAndImportPriority$'`.

## 0022 · Deferred dependencies in Metro graphs

Track eager dependencies independently of the order in which Metro
writes binding functions. Allow a cycle through Lazy or Provider,
while still rejecting a second, eager path to the same binding.
Run `go test -count=1 ./internal/driver -run '^TestMetroDeferredCycle$'`.

## 0023 · Metro injection across visibility boundaries

Generate and use a members injector for private and protected properties.
Find an external companion's singleton on its declaring class even
when the companion loads first. Check JVM execution with a dependency
compiled by kc and with one compiled by kotlinc and Metro, plus a
negative check for source access.
Run `go test -count=1 ./internal/driver -run '^TestMetro(PrivateInjection|KotlinInjector)$'`.

## 0024 · Forwarding a provider result across modules

Preserve the JVM descriptor of an implementation dependency as the
generated Metro graph passes an instance from one provider to another.
A source-level call using the missing type still fails. Check the
three modules with the dependency available only at runtime to the app
using `go test -count=1 ./internal/driver -run '^TestMetroImplementationDependency$'`.

## 0025 · Nested constructor inference

Let a pending constructor lambda use the expected type supplied by the
outer call when the intermediate lambda is still being inferred.
Exercise a String member in the innermost lambda and verify its result
with `go test -count=1 ./internal/driver -run '^TestJvmResults$/^NestedBox$'`.

## 0026 · Inherited Java members

Look up inherited nested annotations in an object expression, include
inherited static fields in superclass constructor arguments and match
a Kotlin setter override against its generic Java accessor pair.
Run `go test -count=1 ./internal/driver -run '^TestInheritedJavaMembers$'`.

## 0027 · Smart casts and argument scope

Give a constructor parameter priority over an outer property in the
superclass call. Preserve non-null facts inside safe assignments and
smart cast final Java fields declared in the same compilation. Let an
indexed read infer its result from a cast just as an explicit get call
can. Check both nullable paths and the Java module boundary with
`go test -count=1 ./internal/driver -run '^TestJavaSourceField$|^TestJvmResults$'`.

## 0028 · Inference across returns and property initializers

For a postponed return, use the matching supertype of another branch
to infer type arguments. An empty List and a MutableList of strings
can both be a List of strings. Check a member call on a named receiver
before inferring a same-named property as a possible extension function
value. This avoids introducing a cycle between property initializers.
Run `go test -count=1 ./internal/driver -run '^TestJvmResults$/^(EarlyList|CodeCycle)$'`.

## 0029 · Constant JSON property names

Read constant references in property SerialName annotations after
symbol registration and before generating serializer bodies. Unsupported
keys must report an error instead of defaulting to the property name.
Check constructor and body properties with
`go test -count=1 ./internal/driver -run '^TestSerialization$/^constant_property_names$'`.

## 0030, 0032 and 0033 · Serialization names and scopes

Resolve constant references in the annotation's own scope after registering
all declarations. A companion constant or nested object can hide a file
declaration. Apply the same lookup to properties, sealed subclasses,
objects, enums and their entries. Report an unsupported name when the
constant cannot be read. For a plain enum in a compiled library, read
the annotated fields in ordinal order and keep the other entry names.

The JVM tests check the encoded JSON and decode it again. The enum
library is compiled separately with kotlinc. Run
`go test -count=1 ./internal/driver -run '^TestSerialization$'`.

shortcut: The serializer rejects some valid constant expressions, including
a reference initialized with a string template and concatenation written
directly in SerialName. Extend constant evaluation when a target needs
these forms. Check the exact wire names against kotlinc.

## 0031 · String switches

Hash the UTF-16 units in a string case exactly as the JVM does. Otherwise
a lone surrogate or a pair assembled from separate constants can reach
the wrong switch branch. Test a switch large enough to use hash buckets
with `go test -count=1 ./internal/driver -run '^TestJvmResults$/^EscapedUnits$'`.

## 0034–0035 · Injected properties in libraries

Read a private property's Metro qualifier from its annotation method.
Use the members injector for a protected setter in an external class.
The test graph offers two strings and checks that the requested named
one arrives. Both the kc and kotlinc libraries must initialize the
protected property. Source-level private access still fails. Run
`go test -count=1 ./internal/driver -run '^TestMetro(PrivateInjection|KotlinInjector)$'`.

## 0036 · Collection dependency cycles

Give each set or map binding a stable identity. A lazy request may create
the function first, but building the collection still needs every eager
element. Record those edges once and check later requests against them.
Verify both the legal lazy cycle on the JVM and rejection of a second
eager path with
`go test -count=1 ./internal/driver -run '^TestMetroDeferredCycle$'`.

## 0037 · Conditional Java callbacks

Preserve an explicitly nullable parameter when a Java callback lambda
is the result of a branch. The unsafe cases cover if, when and try.
Check a safe conditional callback and the existing callback instance
alongside them with
`go test -count=1 ./internal/driver -run '^TestJavaArrayAndCallbackParameters$'`.

## 0038 · Nullable delegate factory results

Constrain the returned ReadWriteProperty by the declared property type.
A factory whose value type is T? can satisfy a String? property with a
non-nullable T. Check assignments of a string and null, plus inference
inside an observable delegate's callback, with
`go test -count=1 ./internal/driver -run '^TestMemberCalls$'`.

## 0039 · Inline scope parents

Keep a caller's local in its own scope when it ends at the same
instruction as an inlined call. Map a copied lambda's defining scope to
the corresponding marker in the caller. Compare local names against
kotlinc for a trailing call and three nested calls across a library
boundary with and without numbered library scopes. Run
`go test -count=1 ./internal/driver -run '^(TestNumberedInlineScopes|TestNumberedInlineLibrary|TestSMAP)$'`.

shortcut: When the caller is also inlined, a local whose range ends
with a nested call can still get the nested scope number. This affects
debugger names only. Track parameter identity explicitly when extending
debugger support and compare the numbered local table against kotlinc.

## 0040 · Inline returns after a lambda

A lambda passed to an inline function runs with its caller's prefix of
the inline stack. A nested call can append into unused capacity and
overwrite a suspended copy. After a catch, the return then jumps to the
nested call's already placed label. Limit the saved prefix's capacity to
its length for both default arguments and the function body.

Blood exposed this on Kotlin's `unmatchedInlineMarkers.kt`. A slice of
compressed pointers starts with more spare capacity than the equivalent
Go slice. Two extra levels of inlining reproduced the failure in Go.
Check both direct invocation and forwarding through a compiled library
with `go test -count=1 ./internal/driver -run '^TestInline(Catch|Forward)Return$'`.
Both tests run the generated main with JVM verification enabled.

## 0041 · Data class copy visibility

Now in Android passes `-Xconsistent-data-class-copy-visibility`.
Give the generated copy method the primary constructor's visibility,
including the module suffix for internal methods. Preserve the public
method for `@ExposedCopyVisibility` and diagnose redundant annotations.
Check JVM names, flags and calls from another module with
`go test -count=1 ./cmd/kc -run '^TestCopyVisibility$'`.

## 0042 · Compose function keys

Tasks requests `generateFunctionKeyMetaAnnotations`. Forward this
option, validate the value and emit runtime-visible `FunctionKeyMeta`
annotations. Use the compiler's own Compose group key. Convert source
spans to UTF-16 offsets, including supplementary characters. Test enabled
and disabled output, group keys, accessors and interface implementations
with `go test -count=1 ./cmd/kc ./internal/driver -run '^Test(OptionFlags|ComposeFunctionKeys)$'`.

## 0043 · Disabled Redacted plugin

Tasks leaves the Redacted compiler plugin on the classpath for debug
builds. Require the exact plugin coordinates and a single explicit
`enabled=false`. Reject enabled, conflicting and unspecified settings.
From the project root with the pinned Tasks checkout, run
`python3 tools/apps/check_redacted.py go`. The probe verifies the
unmasked result and compiler identity, then requires a strict failure
with masking enabled. Repeat with `blood` after translation.

## 0044 · Assertions in when conditions

A subjectless `when` evaluates a condition such as `test(s!!)` even if
the function returns false. Carry facts from evaluating the condition
into later branches, including invalidations. A short-circuited call or
a safe call can skip its arguments. Check all three cases against the
diagnostics of Kotlin 2.5.0 with
`go test -count=1 ./internal/check -run '^TestWhenAssertionFlow$'`.

## 0045 · Line breaks before extension names

A protobuf generator wraps long receiver types before the dot of an
extension function. The parser already found that dot. Allow a newline
before it when checking the parsed type. Run
`go test -count=1 ./internal/syntax -run '^TestExtensionDecls$'`.

## 0046 · Extra Parcelize markers

Tasks uses a multiplatform marker for Parcelable classes. Forward each
`additionalAnnotation` argument to Parcelize, preserve it in the library
cache key and honor import aliases and sealed parents. Reject the option
without the plugin. Check command-line handling and JVM parcel round
trips with `go test -count=1 ./cmd/kc ./internal/driver -run '^Test(OptionFlags|Parcelize)$'`.

## 0047 · Branches beyond a signed 16-bit offset

Room's generated schema validator needs a jump of 45,612 bytes.
Recompute the layout when a short jump overflows. Emit `goto_w` for a
long jump. For a conditional, invert it over the wide jump and emit a
frame for its new target. Recalculate switch padding and move the frames,
debug ranges and exception handlers with the instructions. Repeat if
another short jump overflows. Keep the JVM's 65,535-byte code limit.
Run `go test -count=1 ./internal/classfile`. The tests include a loop with
both switch encodings executed under JVM verification, a second jump
forced to widen by the first and a method exceeding the size limit.

## 0048 · Parcelize type aliases

Resolve the annotation class on a raw parcel value. The Android
actual type alias in Tasks names `kotlinx.parcelize.RawValue`. An
unrelated annotation with the same simple name gives no such permission.
Check a nullable map containing arbitrary values in the extra-marker
round trip with `go test -count=1 ./internal/driver -run '^TestParcelize$'`.

## 0049 · Calls without an explicit receiver

Check argument types before choosing a member or constructor over
an imported library function. Keep an applicable constructor available
past an incompatible extension, including a fun interface constructor
when the library declares a function of the same name. Look up
`CharSequence.get` on implicit receivers and function properties on a
smart-cast `this`. Verify six programs against a separately compiled
library with `go test -count=1 ./internal/driver -run '^TestUnqualifiedCalls$'`.

## 0050 · Inlining through a local copy

An inline function compiled in a separate module may have copied its
function parameter into a local before invoking it. Track that local if
every store copies the same parameter, with no jump into the store.
Check alternate entries and overwritten slots, then suspend and resume
inside the inlined call with
`go test -count=1 ./internal/inline ./internal/driver -run '^Test(ParameterAliasStores|InlineParameterAlias)$'`.

## 0051 · Long coroutine branches

Finish patching spill loads and stores before widening jumps changes
their byte offsets. Run a state machine with a branch over 32 KiB through
suspension and resumption with
`go test -count=1 ./internal/driver -run '^TestLongCoroutine$'`.

## 0052 · Constants on annotation classes

Publish companion constants on their enclosing annotation class, where
separately compiled clients look up both imports and qualified names.
Check both forms with
`go test -count=1 ./internal/driver -run '^TestAnnotationCompanion$'`.

## 0053 · Local functions and suspend receiver types

A function-valued parameter can share a name with a local function.
Look past it for a callable reference or a call whose arity it cannot
take. Recognize a suspend function type with a parenthesized receiver.
Check with `go test -count=1 ./internal/driver -run '^TestLocalCallOverload$'`
and `go test -count=1 ./internal/syntax`.

## 0054 · Suspend lambdas through inline defaults

When replacing a suspend function invocation with its lambda body, drop
the continuation passed to the replaced call. Keep the suspension markers
of the inlined body. Test a real suspension and the store on resume across
a module boundary with
`go test -count=1 ./internal/driver -run '^TestSuspendInlineDefault$'`.

## 0055–0058 · Library calls and flow across branches

- 0055 resolves factories on an object with a nested interface of the
  same name. Use the known fallback of an Elvis argument to rule out
  constructors that cannot take it.
- 0056 keeps a non-null type across a try block if the assignments inside
  an in-place lambda also preserve it. Test nullable writes separately.
- 0057 infers a factory's invariant result argument together with the
  enclosing lambda when earlier arguments constrain it.
- 0058 uses a common generic supertype to infer an unfinished branch in
  a nested call. Keep enum entries out of a companion's property lookup.

Run `go test -count=1 ./internal/check ./internal/driver -run '^Test(LibraryFactories|TryAssignedInPlace|TryNullableWrite|SaveableStateInference|BranchCalls)$'`.

## 0059–0060 · Android class files

Use the existing initializer spellings for inlined objects and suspend
lambdas. DEX rejects angle brackets in class names. An explicit override
of `CharSequence.get` produces a JVM `charAt` bridge, so delegation must
leave that method to the override. Verify the names and dispatch with
`go test -count=1 ./internal/driver -run '^Test(InlineInitializerNames|DelegateCharSequence)$'`.

## 0061–0062 · Statement boundaries and overloads

Preserve line breaks inside lambda blocks in string templates. Distinguish
a call to `field(...)` from a property access. Continue to an applicable
library function past an inapplicable local or companion extension.
Include source primary constructors when comparing factories. Resolve
inner constructors once, preserving explicit alias arguments. Check a
suspend type for nullability after parsing its parentheses.

Run `go test -count=1 ./internal/syntax ./internal/driver -run '^Test(LaterErrors|StatementCalls|GenericConstructors)$'`.
Recheck both Kotlin suites, including the diagnostic locations and names.

## 0063–0065 · Tasks and Metro

- Recognize non-null Java string constants. Runtime-initialized platform
  fields still require a null check. Resolve a factory argument that ends
  in a scope call once. Let a discarded safe-call result have its own type.
- Preserve the boxed return of a suspend call passed directly to an erased
  parameter or returned from a suspend lambda. A Java proxy can return null
  here. Premature unboxing crashed the setup of 392 Tasks tests.
- Compare captured `out` projections using the platform upper bound of a
  Java type parameter. Preserve the errors for invariant arguments, unrelated
  classes and a Kotlin type parameter with a nullable upper bound.
- Retain a library map key on Metro's generated binding method. Check by
  reflection. Reject use on handwritten functions when the target forbids
  it. The fixture compiles the key in a separate module without the plugin,
  as in Element X.

With Metro configured, run
`go test -count=1 ./internal/driver -run '^Test(StaticStringConstant|CallShapes|ProjectedJavaType|MetroMapTarget)$'`.

## 0066 · Element X branches and calls

After an unguarded type branch returns, exclude that class from a later
exhaustiveness check on the same stable subject. Require disjoint prior
type tests. Select an applicable outer member past an inapplicable extension
and let a constructor overload constrain the type arguments of a nested call.
Check all three and the overlapping-branch rejection with
`go test -count=1 ./internal/check ./internal/driver -run '^Test(BranchAndReceiver|WhenExitOverlap)$'`.

## 0067 · Extension bounds and reified arguments

Keep classpath extensions with distinct type parameter bounds, including
declarations in separate files that erase to the same JVM signature.
Check receiver bounds before choosing an extension property. During
builder inference, check reified arguments after the pending type
variables have concrete values. Exercise the matching calls and reject
an actual non-reified parameter with
`go test -count=1 ./internal/driver -run '^TestExtensionBounds$'`.

## 0068 · First-branch callbacks and inline arguments

Let an implicit-parameter lambda in the first branch of an `if` infer that
parameter from a later function value. Keep each branch's own flow facts.
When publishing a library inline function, evaluate constructor arguments
that use inline parameters before allocating the object. An inlined caller
can suspend there. Run
`go test -count=1 ./internal/driver -run '^TestSuspendArguments$'`.
The caller suspends twice and checks both values after resuming.

## 0069 · Suspension frames and delegated defaults in libraries

Library bytecode can leave locals in a stack map frame after an inline
suspension point. Initialize the new slots on resume and check liveness
after code generation. Stop if the resumed code needs any of their values.
Retire private locals at the end of an inlined body to keep subsequent
suspensions from reading those slots.

Some library metadata repeats default flags on delegated functions. Use
the interface that declares the defaults when selecting the JVM method.
Run `go test -count=1 ./internal/check ./internal/driver -run '^Test(ImportedLibrary|DelegatedDefaultFlags)$'`.
These tests include a caller of a kotlinc library and a separate metadata
case for the repeated flags.

## 0070 · Objects inside suspend lambdas

Keep a suspend lambda's receiver when the only use is in an object
expression. The constructor must capture that receiver. Previously it
received the continuation, which failed when the listener ran. Check
both a member and an extension on the captured interface with
`go test -count=1 ./internal/driver -run '^TestSuspendReceiverObject$'`.

## 0071 · Metro declarations in a library

Find a graph extension's nested factory in the class file and include
its parameters when resolving bindings. Read the static provider declared
by a Kotlin object. Resolve unqualified objects to their singleton, including
a named companion that contributes a binding. Keep explicit classes and
their companion bridges distinct. Check the two-module examples with
`go test -count=1 ./internal/driver -run '^TestMetroClassPath$'`.

## 0072 · Local function references

Resolve a callable reference to a local function that shares its name
with a parameter. Reading the parameter and discarding its value used
to produce a callback that did nothing. Invoke the reference and check
the captured argument with
`go test -count=1 ./internal/driver -run '^TestLocalListener$'`.

## 0073 · Writes to imported fields

Bind writes to the imported Kotlin object's identity, even when a local
class has the same simple name. Exercise an assignment, an increment and
a compound assignment through an alias. Reject the read-only field with
`go test -count=1 ./internal/driver -run '^TestImportedFields$'`.

## 0074 · Runtime dependencies of Metro graph extensions

Metro's generated extension classes live inside the root graph. Resolve
library binding and assisted factory types there, including the descriptors
of runtime dependencies. Keep the access specific to the generated graph
position and class identity. A source call accessing the same implementation
class in the same file must still fail for its missing supertype.

Run `go test -count=1 ./internal/driver -run '^TestMetro(Extension|Implementation)Dependency$'`.
The fixtures build three modules. The last module compiles without the
first on its classpath. The JVM verifies and runs all three together.

## 0075 · Closures created inside Compose cache calculations

`remember` runs its calculation only on a cache miss. If the compiler
caches a captured lambda inside that calculation, the next composition
can read the lambda in place of the enclosing value. Mihon crashed on
this cast when building its navigation decorators.

Read `@DisallowComposableCalls` on source and library parameters. Keep
the caller's slots untouched when creating closures inside the inlined
calculation. Reject an explicit call that would capture the caller's
Composer with Kotlin's `CAPTURED_COMPOSABLE_INVOCATION` diagnostic.

Run `go test -count=1 ./internal/driver -run '^TestCompose$'`. The Kotlin
driver changes state and recomposes with the same key. The fixture reads
the cached wrapper, invokes its content and checks a regular closure
created through nested inline calls. The existing output stays unchanged.

## 0076 · Calls after a smart cast of this

A function-valued property of a narrower type can take an implicit call.
If its arguments do not fit, try the outer overloads. Probe the receiver
on a copy of the call so a rejected property invocation cannot mark the
chosen function as a call through a value in generated code.

Run `go test -count=1 ./internal/driver -run '^TestUnqualifiedCalls$/^Smart$'`.
The Boolean argument invokes the property. An integer literal, a computed
integer and a call with no arguments select the top-level functions.

## 0077 · Kotlin Gradle plugin 2.1 and separate KSP generation

Read the JVM default method setting from the free compiler arguments
when the plugin has no typed getter. The target language stays Kotlin
2.5.0. KSP 1 can leave its registrar on the compile classpath after a
separate task runs. Require generated input and reject KSP options on the
compile task. The Blixt Wallet build compiles both Room implementations.

Run `python3 tools/apps/check_ksp.py go` and repeat with `blood` from the
repository root. The probe checks the generated input, the compiler
identity, JVM output and strict rejection with active options or no
generated input.

## 0078 · Inherited getters and captured properties

Check Java subinterfaces for default methods implementing Kotlin
read-only properties. Match the JVM signature and reject a more specific
interface that makes the getter abstract again. In a callback object,
carry the enclosing receiver's smart cast of its stable property into
the object. A mutable property stays nullable.

Run `go test -count=1 ./internal/driver -run '^Test(JavaDefaultGetters|OuterCallback)$'`.
Both cases include a JVM run and a rejection.

## 0079 · Java arrays in method implementations

When a Java superclass implements a Kotlin method, the Java array can
be on the implementation side of the override. Match its invariant form.
Exercise both a compatible reference array and a different element type
with `go test -count=1 ./internal/driver -run '^TestJavaArrayImplementation$'`.

## 0080 · Shadowed callable references

A parameter sharing a name with a top-level function could turn a
zero-argument callback into a no-op or invoke the parameter instead.
Resolve the reference without ordinary local variables and parameters.
Keep constructor properties visible and consider receiver methods.

Run `go test -count=1 ./internal/driver -run '^Test(Local|Shadowed)Listener$'`.
Check both compatible and incompatible parameter arities, the actual
side effects of the top-level function and a member, and rejection of
a reference whose target takes an extra argument.

## 0081 · Compose metadata across files

Record the file that declares each lambda alongside its name. Inlining
can generate a lambda method in another file. Use the original source
for its UTF-16 offsets, and serialize access to each lazy syntax tree
when several workers read it. Keep generated Metro files without source
text out of the lookup.

Run `go test -race -count=1 ./internal/driver -run '^Test(ComposeFunctionKeys|InlineComposeOffsets)$'`
on a host with the Go race detector. The two-file test exercises an
inline body whose line does not exist in the caller. Both the original
and the copy must carry offsets 122 and 125 as on Kotlin 2.5.0.

## 0082 · Methods of inlined object expressions

Inline functions can also contain object expressions that implement a
composable method. The ordinary index of file and class members does
not see those local declarations. Record their source during the
existing lambda traversal. The copied override in the caller must
still describe the original method.

Run `go test -count=1 ./internal/driver -run '^TestInlineComposeObject$'`.
The caller is one line long. Its copy of the method from line 32 must
have the same offsets of 231 and 255 as on Kotlin 2.5.0.
