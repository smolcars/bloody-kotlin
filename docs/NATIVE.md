# Phase 4 · Native Blood

The starting point is [52ff95a](https://github.com/smolcars/bloody-kotlin/commit/52ff95a3291237b36379a7715955d0257f1fc662).
Both programs already build without Go. The work here is to replace the
Go conventions inside the Blood source. Keep Kotlin at 2.5.0. A migration
must leave the observable compiler and test behavior intact.

## How to resume

Start at the first open item. Read its callers, tests and shared layouts.
Write down who owns each value and how long it lives, especially across
callbacks, recovery, threads and compile requests. Reproduce a bug before
changing behavior. Convert one complete operation at a time. Port the
callers, then remove the old path. Check off the item with the commit
that passes its checks. Record any remaining adapters and the condition
for removing them. Use [the build guide](INDEPENDENCE.md) for commands.

For a package inventory, run these from the repository root. The matches
locate dependencies. A falling count alone cannot establish correctness.

```sh
git ls-files 'compiler/*.blood' | cut -d/ -f2 | sort | uniq -c
git grep -lE 'rt\.|go\.|typeid\.|gen\.|anon\.|lit\.' -- 'compiler/*.blood'
git grep -nE 'rt\.(gc_|defer_|frame\(|handle\()' -- compiler/cmd/kc
```

## 4a · Establish the checks and own the server lifetime

- [x] Establish a repeatable memory, wall and CPU baseline. Verify the
  result of every timed compilation on the JVM, outside the timed window.
- [x] Give the server an explicit session and a request lifetime. Keep
  the classpath cache alive. Reclaim request storage with workers idle.
  Prove that good builds, diagnostics, invalid requests, buffered input,
  class output failures and EOF retain their protocol behavior.
- [x] Check repeated requests, changing programs and cached dependencies.
  Require bounded growth on a fixed workload. Record peak memory and any
  latency tradeoff. Test inputs that exceed the old test collector's limit.
- [x] Exercise native numeric operations on all narrowing widths, including
  signed boundaries. The native test passed for every width. The same
  three functions serve Kotlin integer literals and Java constants. The
  package comparisons still use their original expected values.
- [x] Add the Linux push check. The pinned Linux download passed the
  checksum check. All 24 Blood tests, workspace type checking and all
  44 Python tests passed on macOS and Linux. See the [CI budget](#ci-budget).
- [x] Run the shared checks below, review and record the first delivery.
  See the [verification](#4a-verification) and [review](#4a-review).

## 4b · Values and collection ownership

- [x] Replace the three `intbits` operations with native casts and shifts.
  All three original package cases passed alongside the width test.
- [x] Run all 21 original integer vectors in three native tests. The
  package dispatcher calls the same checks under the original three names.
  All 27 native tests and the three original package identities passed.
- [x] `jvmstring` — check UTF-16 indexing, modified UTF-8, malformed bytes and
  isolated surrogates before converting the builders and decoders.
- [x] `mavenver` — parse into owned numeric and qualifier items. Sort
  parameter indices stably and retain the first spelling of equal versions.
  Only traced strings enter the syntax visitor. All 34 native tests and
  workspace check passed, including pairwise ordering, decimal overflow,
  equivalent versions, omission masks and the unversioned overload.
  Review found a cycle in the legacy comparison. Mixed `1`, `1-sp`,
  `1.0-alpha`, `1.0` and `2` produced five rows instead of four after a
  sort, causing a false JVM clash in both constructors and functions.
  Deduplicate before ordering. The added test failed with five rows
  before the fix. All 39 native tests and workspace check then passed.
  With 21 distinct versions, a cycle across the old insertion run
  boundary changed the JVM constructor signature. The regression test
  picked parameter 19 instead of 18. Preserve the original 20-element
  runs and symmetric merge splits using native indices and slice
  rotations. Added a shuffled 83-version test covering every omission
  mask. All 42 native tests and the workspace check passed.
- [x] `langfeat` — compared all 461 name/default pairs, 21 flag IDs and
  four prerelease switches with the original constant data. Native tests
  cover unknown and unsupported flags, overrides, duplicates, stable output
  and malformed directive names. All 37 native tests and workspace check
  passed. Keep the argument frame and the conformance runner's global
  settings in traced storage while the flag parser and test registry
  hold references to them.
- [x] Replace string operations at explicit file, token and JVM boundaries.
  Separate raw bytes from validated text. Preserve offsets through Unicode,
  zero bytes, malformed input and compiler diagnostic spans.
- [x] Replace slices with borrowed views or owned growable buffers. Test
  append with shared capacity, aliasing, zero length and nil distinctions.
  Source normalization and the lexer borrow live byte ranges. Literal
  fragments copy into traced storage before the builder is reused. JVM
  operations own their UTF-16 vectors. Only the class reader replaces
  unpaired surrogates. Tested overlapping append with and without growth.
  All 32 native tests, workspace check and 326 package cases passed across
  intbits, jvmstring, classfile, syntax and PSI. Compare diagnostic spans
  in the shared run. Keep traced buffers at the 4c subsystem boundaries.
  Length-only callers now count directly over borrowed input. Checked
  large constants, malformed input, isolated units and invalid code point
  replacement. All 40 native tests and the workspace check passed.
- [x] Move maps and sets to native collections per owner. Exercise equality,
  missing keys, stable output ordering, deletion and concurrent access in
  `cmap`. Remove each compatibility operation after its last caller.
  Feature flags use a native set. Conformance directives use a native
  map of last occurrences with a separate vector for source order.
  One generic table now serves 12 use sites with different key and
  value types. Its lock stays at byte zero, traced map handle at byte
  eight, and shared pointer at four bytes. Read and write recovery still
  use the two existing dispatcher slots. The checker visits entries
  through typed closures. The concurrent map tests passed in the macOS
  and Linux release verifiers. See [4b verification](#4b-verification)
  and [review](#4b-review).
  shortcut: Shared tables still use the traced heap for handle keys and
  values, move storage when the collector can trace keys and values
  in a native collection or when they no longer contain handles.

## 4c · One compiler subsystem at a time

Within each row replace boxed values, offsets and synthetic control flow
with named types, enums, ordinary loops, direct calls and scoped cleanup.
Move package tests with the implementation. Keep adapters at the unported
edges until both sides agree. Use the following checks in addition to the
shared checks.

- [x] `cmd/kc` and `driver` — options, response files, error status, input
  streams, classpath lifetime and worker shutdown. The first release
  verifier matched all 24 CLI cases and 2,826 driver cases (450 existing
  skips). Repeat multi-module builds in the shared checks.
  Response file words own their bytes until copied to the flag parser.
  A batch holds its input and output handles until every worker joins.
  Workers own disjoint indices. The scheduler takes one entry for all
  four job kinds. Callbacks that outlive an expression keep a traced
  environment. Each scratch frame is released on normal scope exit.
  Runtime recovery still unwinds panics. The formatter and test reporter
  keep their existing interfaces at the boundary.
- [x] `syntax`, `psi` and `javasrc` — token positions, error recovery, syntax
  trees, Java source discovery and malformed inputs. The release verifier
  passed all 239 syntax, 38 PSI and 16 Java source cases. Parser captures
  share the syntax tree handles for the lifetime of their owner.
- [x] Give the classpath name filter pointer-free storage. The
  unchanged analysis retention case passed three times and all 21
  classpath tests passed. The allocator trace identified filter data
  that looked like an interior handle into an old syntax tree.
- [x] `classfile`, `classfile_test`, remaining `classpath`, `kmeta`, `kcabi`
  and `metadump` — JDK lookup, jar and directory precedence, binary
  metadata and mixed compiler clients. Matched 45 classfile, 21 classpath,
  21 metadata (two existing skips), 8 ABI and 22 interop cases. Readers
  hold their source through parsing. Scoped callbacks close resources.
- [x] `types` — canonical identities, substitutions, nullability and cycles.
  The four type tests and all 855 checker tests passed. Canonical symbols
  still belong to the traced heap and keep their original identities.
- [x] `check` — compare all diagnostic details after each group.
  The first pass applied the same scope and capture changes to all five
  areas. All 855 checker cases passed. All eight Kotlin reports matched
  the frozen results, including individual marks and warning details.
  - [x] Declaration lookup, imports, symbols and scopes.
  - [x] Subtyping, constraints, inference and overload resolution.
  - [x] Expressions, receivers, lambdas, operators and smart casts.
  - [x] Control flow, initialization, visibility and warnings.
  - [x] Annotation and plugin checks, including Compose and serialization.
- [x] `analysis`, `kaops` and `interop` — symbol lifetimes, facts, optional
  dumps and invalidation. The first run matched 77 analysis, 93 analysis
  API and 12 operation cases, including six existing skips. Recheck
  retention and all 22 mixed compiler clients in the final verifier.
- [x] `lower`, `inline` and `codegen` — captures, inlining, default arguments,
  coroutines, plugin output, exception tables and JVM verification. Matched
  1,892 lowering (31 existing skips), six inline and three codegen cases.
  Per-method workspaces release after deferred callbacks. Output class
  bytes remain owned by the writer.
- [x] `bench`, remaining `cmd` tools and test infrastructure — preserve every
  discovered test, subtest, skip reason, report and test-only flag. The
  verifier passed 29 conformance cases and the four sharding checks.
  Subtests report through the parent test record without pointer arithmetic.
- [x] `entry.blood` and `main.blood` — check startup, arguments and exit
  status in both builds. Only the verifier supplies registration code for
  test flags, parser fixtures and conformance. The CLI matched 4b on
  16 startup probes, including rejection of all three test-only flags.
  The verifier listed CLI tests and passed the 29 conformance and ten
  foundation cases.

### 4c · Shared operations

- [x] Use direct predicates, typed captures and generic slice operations.
  The traversals keep the entry length, read elements when visited and clear
  removed elements for existing aliases. Recursive predicates call themselves
  directly. Removed 1,887 unused specializations. Indirect callers still go
  through the original numbered dispatcher. The second checker comparison
  passed all 855 cases and matched all eight Kotlin reports. All 18 CLI
  comparisons with 4b agreed on status, output, diagnostics and class bytes.
- [x] Project traced records by field. The first 4,332 distinct projections
  agreed with their old byte positions. Layout probes checked all 1,497
  distinct callback size and slot combinations. Explicit padding preserves
  the capture positions the runtime needs during recovery. Reading and
  writing a field never copies adjacent mutable fields. Keep declaration
  order, padding and the collector bitmap together when editing a record.
  The release verifier and Kotlin comparisons above include these changes.
- [x] Borrow embedded parser state, class readers, symbol tables and
  locks from their owners. Checked 4,603 distinct projections after
  extending the layout probes to cover these paths. Interior handles
  still go through the collector when the field is unaligned. The raw
  interior pointer in the retention test exercises that contract.
- [x] Dispatch syntax by node kind. All 688 switches containing only
  supported syntax pointer tags or nil now use `syntax.Node`. A view
  borrows its payload, which can be a typed null. The new test covers
  the difference between a missing interface, a typed null, a concrete
  identifier, a different node kind and a non-syntax value. Mixed
  interface switches retain their foreign cases until 4d.
  Seven guards now test the node kind and its extra conditions in two
  steps. All 47 native tests ran again, workspace checking passed and
  the normalized lint warnings match 4b.
- [x] Read slice records through typed elements. Resolve a writable
  field before calling code that can change its backing array. The
  nested write test checks alignment, aliasing and adjacent fields.
  Union keys now use a local four-element record. Long lists still
  intern the remaining types in slot four. The CLI passed the direct
  probes and all 47 native tests passed without a verdict cache.

## 4d · Retire the compatibility layer

- [x] Use typed Blood operations for in-place edits, binary searches
  and ordering. Preserve aliases, zero discarded tails, keep stable
  ties in input order and retain the original quicksort pivot rules.
  Removed the reflected sorts, per-type sort implementations and 128
  dispatchers without callers. All 51 native tests, workspace checking
  and 34 CLI comparisons with 4c passed.
- [x] Replace map and slice iterators. The output worker consumes a
  queue of name slices. Its producer collects names before sending,
  including names from the previous build. Character matching advances
  by one rune after an empty match. All 52 native tests and workspace
  checking passed. The four output-worker tests, 22 interop tests,
  four shard checks and six focused packages matched the baseline
  (1,057 passes and five expected skips in the six packages).
- [x] Replace the comparison helpers and six weak pointer types. A weak
  key uses its registration token for equality and hashing. A resolved
  value still needs a root while it is live across collection. The
  54 native tests and workspace check passed. The release verifier
  matched 22 interop cases, four shard checks and 170 analysis results
  including five expected skips. These cover retained, released and
  replacement objects. Keep the collector while these users need it.
- [x] Move byte searches, prefix and suffix checks, joining, splitting
  and replacement to the string type. Preserve byte offsets and advance
  one rune for empty patterns, including malformed input. All 55 native
  tests, workspace checking and the 34 CLI comparisons with 4c passed.
- [x] Move Unicode operations and text I/O to `compiler/text`. A writer
  owns the buffer. Published strings can share its current prefix, so
  reset drops the buffer. A reader owns its cursor and previous rune.
  Replacement rules run in order and do not scan replacement text.
  All 56 native tests, workspace checking, 34 CLI probes, 22 interop
  cases and four shard checks passed. All 6,219 package outcomes and
  all eight Kotlin reports matched.
- [x] Inline both layout helpers inside field selectors. Preserve the
  owner type, alignment and padding. The [field experiment](#field-evaluation-in-4d)
  compares releases. Check the collector transitions on every host in
  the Linux stack guard test. All 56 native tests and workspace checking
  passed. Lint has 504 warnings, all present before this change.

- [x] Replace the packed registry with 861 named cases and direct calls.
  Only the verifier registers test flags and dispatches the runner. Each
  run owns its quiet setting and shard counter. Parents number duplicate
  names before sharding. Each report owns its worker and cleanup stack.
  The registry stores no callback IDs. Keep the old space reserved until
  remaining data offsets can move. All 6,219 package results matched,
  including the two fuzz tests. All 56 native tests passed on the Mac.
  Interop and shard checks passed, as did 71 CLI and verifier argument
  comparisons against 4c. All eight Kotlin reports matched.
  `shortcut: failed and skipped workers park after notifying the runner,
  replace parking when worker cancellation can unwind all nested calls.`

- [x] Give each command its own option definitions and supplied names.
  A binding points to the caller's value. Aliases share a value and
  repeatable options still run their callbacks in argument order.
  The verifier registers its own options during startup. Removed five
  global flag slots, reflective setters, usage callbacks and flag visits.
  Both hosts passed 56 native tests and workspace checking. Compared
  exit codes, stdout and stderr with 4c on 44 compiler commands, 14
  verifier commands and 13 package selections. All 71 matched. So did
  34 CLI probes, six packages, 22 interop cases and four shard checks.

- [x] Give byte readers a cursor and buffers an owned backing array.
  Use one UTF-8 decoder for strings and byte slices. Incomplete input
  can span reads. Bad bytes advance one byte. Trimming returns views,
  replacement returns a copy. An added regression test caught a nil
  result after replacing every byte. Count matches before allocating
  to keep the original length, capacity and empty result.
  All 35 runtime tests passed on Linux. The Mac ran 58 native tests
  and workspace checking. Both release builds passed the comparisons
  again after the capacity fix. See the first 4d review below.

- [x] Replace the generic error search with typed lookups for the five
  error types requested by this compiler. Test identity before custom
  matching and visit joined errors in depth-first order. Retain the
  backing reader when borrowing or limiting it. A random read inside a
  section leaves its stream cursor alone. Removed the discard pool and
  unused dispatch helpers. All 58 native tests and workspace checking
  passed on the Mac and Linux. The combined release checks below
  cover this change with buffered I/O.

- [x] Replace buffered I/O and the four line scanners. Keep incomplete
  runes across refills and return a pending error after the last byte.
  Preserve short writes and the first write error. Each scanner borrows
  a line until the next scan and copies text only on request. Keep the
  larger limit for JVM subprocess output. All 58 native and 44 tooling
  tests passed. Checked both the compiler and the Linux verifier.
  Lint reported 475 inherited warnings and no new warning classes.

- [x] Give all 39 directory visitors typed arguments. A host walk
  starts with a link check. A rooted filesystem follows a symlink
  at the root. Both visit sorted entries before descending. Metadata
  visitors see any listing error on the first visit. Keep the different
  handling of a skipped directory and a skipped file. Removed three
  callback dispatchers, the specialized walks and the packed arguments
  for each visitor. The 59 native tests and workspace check passed.
  The direct test below exercises the traversal and copy callers together.

- [x] Replace the filesystem adapters with a typed file entry, shared
  path errors and direct directory copies. The two copy callers both
  use host directories. Keep exclusive creation, relative names on
  source errors and the existing close callback during panic recovery.
  Test valid UTF-8 names, dot components, separators and empty paths.
  Removed the last `go.io` and `go.int.oserror` packages. All 60 native
  tests, 44 tooling tests and workspace checking passed. Lint still
  returns a failure for 475 inherited warnings. No new warnings.

- [x] Verify the walk and copy operations independently of cache hits.
  `python3 tools/compare_packages.py filetree` runs the direct test.
  It uses a temporary directory to exercise traversal order, both skip
  rules, a missing directory during listing, root and nested symlinks,
  relative errors and refusal to overwrite a file. The full comparison
  keeps all existing expected results and runs this test separately.
  The release verifier passed this test and 39 other focused tests.
  All 60 native tests, 44 tooling tests and workspace checking passed.
  Lint still reports 475 inherited warnings. All 34 CLI, six directory
  and 71 argument comparisons with 4c matched.

### Remaining library work

- [x] Share a byte-oriented path implementation across host and
  slash-only callers. Borrow the parts of each join. Keep Windows volume,
  device, separator and quoting rules explicit. Remove both packed path
  buffers and the duplicate separator settings from the callers.
  On macOS all 61 native tests, workspace checking, 34 CLI probes and
  12 directory and path comparisons with `330b400` passed. These include
  a link cycle, a missing target, relative paths, classpath lists and a
  rejected empty classpath entry. Compare exit status, both output streams,
  emitted file names and every file digest.
  An isolated test compared 6,859 input names per style with the old
  code. It caught a protected Windows root after removing a component
  ending in two dots. Preserve that spelling. All 13,718 comparisons
  passed after the fix. These are lexical tests on a Mac.
- [x] Replace glob expansion and symlink resolution. Use a stack for
  wildcard levels and limit link traversal to 255 hops. Both release
  binaries built. All 62 native tests, workspace checking, 46 CLI and
  filesystem comparisons, two filetree tests and 39 focused compiler
  tests passed. On the Mac, the matcher also agreed with the previous
  version on 98,304 pattern and name pairs across both separator styles.
  The filetree tests cover selection order, malformed patterns, relative
  targets, missing targets and link cycles on disk.
- [x] Give the compiler one locked environment and hand a separate
  snapshot to each child. Map native status values at the host boundary.
  Remove the indirect test logger and environment dispatch. All 62 native
  tests and the workspace check passed. The release verifier passed 42
  focused cases including empty, invalid, replaced and unset variables
  and mutation of a snapshot. All 46 release CLI comparisons matched.
- [x] Move subprocess ownership into [the host package](../compiler/host/process.blood).
  Use typed process and pipe copy records. Only a first start attempt
  owns the prepared pipes. Test a real JVM's exit status and output,
  cancellation before and after start, repeated starts and waits, pipe
  closure and Windows command line quoting. All 62 native tests, workspace
  checking and 43 focused verifier cases passed on the Mac.
- [x] Move file handles out of `go.os`. Use typed access to the
  descriptor, user count, pending close and cursor locks. Retain the
  runtime cleanup stack for panic recovery. The test deliberately
  panics with an active user and a deferred close, checks closed reads
  and a repeated close, then reopens the file and checks its contents.
  It also checks EOF on a partial read, restored cursor and file identity.
  All 62 native tests, workspace checking, five filetree cases and
  39 related verifier cases passed. The release CLI matched all 46 probes.
- [x] Share typed fixed-width and variable-length integer reads and
  writes. Remove the reflective writer after switching its four callers
  in the JDK image fixture to explicit 32-bit writes. All 64 native tests,
  workspace checking and 46 release comparisons passed. The verifier
  passed 97 class file, classpath, ABI, metadata and type cases plus
  five filetree tests. The same two metadata dumps remain skipped.
- [x] Share a typed alphabet across hexadecimal, both Base32 alphabets
  and both Base64 alphabets. The JSON reader and writer now select it
  directly. All 66 native tests and workspace checking passed. Isolated
  comparison with the prior Base32 and Base64 implementations matched
  1,028 encodings and 40,000 generated decode inputs, including the
  returned prefix and error offset. The release CLI matched all 46
  probes. The verifier passed 55 compiler and five filetree cases with
  the same two skipped metadata dumps. Server output, recovery and worker
  counts passed against `330b400`.
- [x] Store running ZIP and zlib checksums directly in their stream
  records. Compare independent CRC-32 and Adler-32 results at 13 splits
  and after two full blocks of the maximum byte value. All 67 native
  tests, workspace checking and 103 focused verifier cases passed with
  the same two metadata skips. The archive test reads valid output,
  truncates each format and changes one bit of each checksum.
- [x] Move zlib framing into the archive package. Keep a single buffered
  source through the trailer and reuse the decoder after reset. All 67
  native tests and the workspace check passed. The release verifier passed
  103 focused tests including JDK images and independent zlib streams
  with and without a preset dictionary. Wrong dictionaries, bad headers,
  truncation and bad checksums failed as expected. The two metadata skips
  were unchanged.
- [x] Move ZIP handling into [the archive package](../compiler/archive/zip).
  Read and write fixed header fields at their wire offsets. Bound nested
  extra fields by their declared sizes. Use typed field access for shared
  records and select stored or compressed data directly. Remove the method
  registries and use the existing panic-safe mutex cleanup for pooled
  streams. All 67 native tests, checking, both release builds, 46 CLI
  comparisons and 103 focused tests passed. The same two dumps skipped.
  Python also read the stored ZIP64 fixture. The verifier rejected an
  unsupported method and a truncated ZIP64 size field in modified copies.
- [x] Resume DEFLATE reads with a typed choice of block, Huffman
  symbol, partial backwards copy or stored bytes. Share the initializer
  with reset and use typed references to the history and code tables.
  All 67 native tests and checking passed. An isolated release verifier
  read 260 independent streams from Python zlib and zipfile at levels
  0 through 9. The 13 inputs include empty, repeated and random data
  up to 230,176 bytes. Python decoded all 26 outputs and the digests
  matched the pre-migration writer.
- [x] Give the [DEFLATE writer](../compiler/archive/deflate/encoder.blood)
  two profiles, JAR level 5 and zlib default level 6. These cover every
  writer call. Remove unused compression modes, unify match history
  and replace the frequency table offsets with typed views. The reader
  accepts all compression levels. All 67 native tests, workspace checking
  and an isolated release build passed. After both changes, 260 independent
  streams decoded correctly. All 26 files written in 4,093-byte chunks
  matched the old bytes and decompressed correctly in Python. The corpus
  includes 32,768 bytes and the three sizes around 65,535. The harness
  tests cover malformed input and JARs built by the JDK tools.
- [x] Write argument lists and complete server replies directly. Keep
  the writer rooted in the session and finish encoding before the single
  write per reply. Native tests (67), checking, the release CLI and all 46
  comparisons passed. Compared with `330b400`, 205 separate server sessions
  matched byte for byte on both streams and returned the same statuses.
  The cases include HTML escapes, Unicode separators, invalid UTF-8,
  syntax errors, wrong argument types and buffered requests.
- [x] Write the verifier's nine [analysis record types](../compiler/analysis/records_test_.blood)
  directly. Compare zero, populated and explicitly empty values in isolated
  release verifiers. All 27 byte comparisons matched, including optional
  pointers to false or empty strings, null and empty arrays, field names,
  order and escaping. All 67 native tests and workspace checking passed.
- [x] Read requests and replies in [protocol](../compiler/protocol).
  Remove the reflective JSON library. Check framing, duplicate fields,
  invalid input and the next valid request in `filetree.TestProtocol`.
  Against `330b400`, all 205 server sessions and 1,251 additional cases
  matched, including every byte at several positions, truncation, and
  nesting on both sides of the 10,000-level limit. All 46 CLI comparisons
  matched. The release verifier passed 225 focused cases with five inherited
  skips across filetree, the CLI, conformance and both analysis packages.
- [x] Remove unused locals from the migrated archive and host packages.
  Keep the channel bookkeeping and receive operations when discarding
  unread values. A cold run passed all 67 native tests and workspace
  checking. Both Python suites passed (18 and 26 tests). Lint still
  exits 1. Its 340 unused locals and four sleeps in tests all occurred
  in `330b400`, which had 475 warnings.
- [x] Replace integer and Boolean conversion and use typed numeric errors.
  [Native tests](../rt/numbers/parse_test.blood) cover prefixes, separator
  placement, saturation and error order. [TestNumbers](../compiler/numeric/numbers_test_.blood)
  checks both append and format operations, parsing in bases 2 through
  36, Boolean spellings and diagnostic identity. Compared with `8b2c06e`,
  11,205 parsing rows, 37,100 integer rows and 21,120 float rows matched
  byte for byte, including error strings and parsed float bits. All 69
  native tests, workspace checking, 44 Python tests, 46 CLI comparisons
  and 205 server sessions passed. Lint still exits 1 with 342 inherited
  warnings, down from 344.
  - shortcut: one-bit signed parsing of negative overflow preserves the
    previous result of -1 without an error, revisit before adding a
    one-bit caller. All signed integer callers use 64 bits.
- [x] Replace floating-point conversion. [Both widths](../compiler/numeric)
  use one scanner and one formatter. Scale and round using local typed
  values and fixed arrays. Keep the immutable powers and shift cutoffs
  in the shared image. The 69,425 rows above still match `8b2c06e`.
  A further 1,392 parsing rows and 122,880 formatting rows matched byte
  for byte. They cover halfway cases, inputs over 1,000 digits, all
  2,048 binary64 exponent fields and both output widths. TestNumbers
  checks binary32 and binary64 round trips, signed zero, subnormals,
  range errors and high-precision rounding. The clean run passed 69
  native tests, workspace checking, both release builds, 44 Python
  tests, 46 CLI comparisons and 205 server sessions. Lint still exits
  1 with 335 inherited warnings.
- [x] Use Blood bit operations, wide multiplication and float intrinsics.
  Keep explicit [JVM remainder and NaN](../rt/numbers/math.blood).
  The general scanner also used a power-of-two scaling helper at this step.
  The old and new implementations returned identical bits on 4,076
  combinations of values and exponents including infinities, NaNs,
  subnormals and signed zero. All 193,697 numeric rows, 46 CLI cases
  and 205 server sessions matched. All 71 native and 44 Python tests
  passed, along with checking and both release builds. Lint still
  exits 1 with 326 inherited warnings.
- [x] Reproduce the seeded test inputs and conformance sampling order in
  [the harness](../compiler/harness/inputs.blood). Pass local state to
  pool operations and shuffle cases directly. Removed the unused dynamic
  calls and both random source implementations. A private verifier
  compared 585,728 pairs of fixture indices and shuffle positions with
  `8b2c06e` across 11 seeds and 13 bounds. Every pair matched. TestInputs
  covers the transition from 31-bit to 63-bit draws. All 71 native and
  44 Python tests, both release builds and checking passed. Five focused
  packages passed 248 cases with five inherited skips. The 46 CLI cases
  and 205 server sessions matched. Lint still exits 1 with 324 inherited
  warnings.
- [x] Read numeric prefixes and source positions [directly](../rt/numbers/scan.blood).
  The five callers need only a seed or line number, or all four fields
  of a decimal span. They retain a valid first field when a column is
  missing, or reject an incomplete span. All 4,352 inputs matched the
  old reader. Running all malformed inputs in one untraced process
  exhausted the old scanner's recovery threads. The comparison used
  34 processes of 128 inputs each. The new reader starts no threads.
  Removed the scanner's power-of-two helper and error mutation. TestNumbers
  checks those exponent boundaries and complete tokens through live parsers.
- [x] Report fatal conformance errors with a single timestamped write.
  All 14 failure paths matched the previous release on exit code, stdout
  and message bytes. Checked each UTC timestamp against the invocation
  interval. All 72 native tests, 44 Python tests, workspace checking
  and both release builds passed. Six packages matched 2,603 passes
  and 455 inherited skips. The 71 flag probes, 46 CLI comparisons and
  205 server sessions matched. Lint still exits 1 with 312 inherited warnings.
- [x] Replace [diagnostic quoting and the corpus literal reader](../rt/quoted).
  Fold the two exception tables into 741 printable ranges. All 1,114,112
  code points agreed with the old classification. All 65,536 two-byte
  inputs matched on normal, ASCII and raw quoting decisions. The same
  pairs in three delimiters, with and without a backslash, matched on
  decoding and errors. Removing the 3,704 bytes from the startup image
  preserved every other byte and offset. All 75 native and 44 Python
  tests, workspace checking and both release builds passed. Five packages
  passed 227 cases with five inherited skips. The 46 CLI comparisons,
  205 sessions, 1,251 additional protocol cases, 14 fatal paths and
  71 flag probes matched. Lint still exits 1 with 310 inherited warnings.
- [x] Replace formatting. [Each call](../compiler/display) owns its
  argument cursor, output and list of wrapped errors. Only calls to
  user methods need recovery. The single and multiple cause layouts
  retain their distinct trace masks. All 966 direct callers use these
  functions. The old reflective map ordering helper remains until the
  reflection migration.
  [TestFormatting](../compiler/display/display_test_.blood) covers
  positional fields, malformed directives, spacing, quoting and the
  order and identity of wrapped errors. A private probe reproduced
  10,283 formatting results and the 779,425 numeric and sampling rows.
  The clean check passed all 75 native and 44 Python tests, workspace
  checking and both release builds. The 46 CLI cases, 205 sessions,
  1,251 extra protocol cases, 14 fatal paths and 71 flag comparisons
  matched. Five packages passed 228 cases with five inherited skips.
  Lint still exits 1 with 294 inherited warnings.
- [x] Store the [Unicode tables](../compiler/text/unicode) as read-only
  spans and case pairs. Share identifier and whitespace predicates
  across the lexer, checker and code generator. Use native UTF-16
  units for Java source escapes and JVM accessor names. Keep a separate
  reference decoder for the 200,000 modified UTF-8 comparisons.
  A private verifier compared the old and new character operations at
  all 1,114,112 code points and three out-of-range values. It compared
  every span, stride, fold extension and sign for 1,300 property-name
  inputs and all 65,536 two-byte names. The original startup image
  lost 92,056 bytes of table initializers. All other bytes and offsets
  matched. The reserved address space is unchanged.
  The Linux draft passed 79 native tests, workspace checking, ten
  filetree tests, the UTF-16 unit test and the class-file decoder test.
  The private probe and the permanent [formatting test](../compiler/display/display_test_.blood)
  both checked recovery from a typed nil error receiver (G-1).
  On macOS, 79 native tests ran and passed. Workspace checking, both
  release builds and 44 Python tests passed. Lint exited 1 with 287
  inherited warnings. All 46 CLI cases, 205 sessions, 1,251 extra
  requests and nine focused packages matched (529 passes, five skips).
- [x] Replace the translated regular expression engine with a
  [matcher](../rt/pattern) for compiler-owned expressions. The parser
  accepts all 174 distinct patterns from the compiler and verifier.
  It rejects unsupported syntax before processing the source. Ordered
  states preserve leftmost choices and greedy or lazy repetition.
  Captures use byte offsets, with a whole scalar consumed for a match
  on a non-ASCII character and one byte for ill-formed input.
  The old and new engines agreed on 4,464 input pairs (174 expressions
  and 12 edge cases, each on 24 inputs). The private check compared
  boolean results, string and byte ranges, repeated matches and four
  replacement templates. The two analysis dumps now share the same
  snapshot name lookup. Removed the unused regex property dictionary,
  retaining all 1,902 spans for the 13 character classes still in use.
  The remaining startup data kept its offsets after removing 888 bytes.
  Sixteen verifier filters selected the same 29 test runs per build.
  The first test placement pulled the compiler into the runtime test
  build. That took 52.92 seconds and 10.05 GB. With the matcher in
  the runtime package, fresh runs took 5.75 and 5.86 seconds with
  all 82 tests executed and under 2.9 GB peak RSS. Workspace checking,
  both release builds and 44 Python tests passed. Lint exited 1 with
  268 inherited warnings. All 46 CLI probes, 205 sessions, 1,251 extra
  requests and nine package comparisons matched (529 passes, five skips).
- [x] Use [clock values](../rt/clock), [durations](../rt/duration)
  and [one-shot timers and cancellation tokens](../compiler/schedule).
  The old and new implementations agreed on 65,536 pairs of DOS date
  and time fields, 65,536 intervals, 26 boundary cases and 2,048
  timestamp samples per zone. The comparison ran on macOS and Linux
  in UTC, New York, Kathmandu, Berlin and Lord Howe. The Windows
  local-time call compiled to target IR. It has not run on Windows.
  The [process test](../compiler/files/process_test_.blood) reproduced
  a pending channel wait after stopping a timer on the previous build.
  The timer queue now removes a pending event under its lock and
  completes any poll for a buffered tick. Ten consecutive process runs
  passed, including manual cancellation racing a deadline. The startup
  image lost another 680 bytes without moving other values.
  All 86 native and 44 Python tests, workspace checking and both release
  builds passed. Lint exited 1 with 223 inherited warnings. The 46 CLI
  cases, 205 sessions, 1,251 extra requests and 11 focused packages
  matched (1,405 passes and five inherited skips).
  - [x] Release a child start's cancellation poll immediately (G-1).
    Three consecutive starts with a live context and an invalid child
    environment left a pending wait in the calling thread. The release
    verifier failed this check before the fix. The same process test
    then passed ten times, including cancellation before and after
    startup and checking pipe cleanup. All 67 native tests, workspace
    checking and 44 Python tests passed. Lint remained at 344 warnings.
- [x] Migrate synchronization. The [shared cells and locks](../rt/shared)
  keep eight-byte slots and four-byte handles. The [parallel package](../compiler/parallel)
  uses the dispatcher's recovery stack to release locks and finish
  one-time initialization. Workers signal completion only after their
  callbacks return. An immutable index points to replaceable values. Removing
  a key clears the old link before a new insertion can publish its own.
  Ten result signatures share one initialization path. The two tags
  still used for values in interface caches retain their identities.
  The [sharing test](../compiler/parallel/sharing_test_.blood) runs in
  the verifier's concurrent inline cache test. It starts 32 workers and
  requires one insertion, one initialization and agreement on the
  returned pair. It checks replacement, a stored nil, removal, reinsertion
  and a panic that must release the lock without a second attempt.
  Twelve runs on each of macOS and Linux passed. Both hosts also passed
  the process and classpath retention tests and all 91 native tests.
  On macOS the workspace check, both release builds and 44 Python tests
  passed. Lint exited 1 with 210 inherited warnings. All 46 CLI cases,
  205 sessions, 1,251 extra requests and 16 focused packages matched
  (1,432 passes, six inherited skips).
  - [x] Keep a fatal worker from waking its joiner during panic handling
    (A-1). The first implementation deferred the completion signal.
    The dispatcher ran it before reporting a fatal error, so the joining
    thread could use incomplete output. The regression test catches a
    panic outside the submitted job and checks the outstanding count.
    It failed before the fix. Now only a worker that returns signals
    completion, including one that recovers internally. The expanded
    test passed 12 consecutive runs on the development verifier.
    All 91 native and 44 Python tests and workspace checking passed.
    Lint still exited 1 with 210 inherited warnings.
- [x] Replace the hash wrappers. The [fingerprint package](../compiler/fingerprint)
  computes the FNV-1a values for Compose keys, Metro names and incremental
  signatures. It also seeds the keys of the intern tables. Test cache
  digests use the standard library's SHA-256 through [one helper](../rt/binary/keys.blood).
  The new code hashes the same fields in the same order, without separators
  that the old code didn't have. This removed seven type tags and their
  dispatch cases. The workspace check, 93 native and 44 Python tests and
  both release builds passed. Lint exited 1 with 210 inherited warnings.
  All 46 CLI cases, 205 sessions, 1,251 extra requests, 23 packages
  (5,730 passes, 489 inherited skips), eight Kotlin reports and the
  server comparison matched.
- [x] Replace the runtime wrappers. The [CLI](../compiler/cmd/kc/profile.blood)
  starts and stops CPU and memory profiles itself and one
  [encoder](../compiler/profile/record.blood) writes their records. Two native
  tests decode those records. The runtime doesn't track waiting threads, so
  `-blockprofile` only ever wrote an empty file. It is no longer an option.
  The probe that failed on the fourth delivery now passes: exit status 2,
  a diagnostic and no output file. Host selection reads the build target, so
  the branches for Plan 9, iOS and Android are gone. The workspace check, 95
  native and 44 Python tests and both release builds passed. Lint exited 1
  with 204 inherited warnings, down from 210. Two usage lines are the
  only difference in 46 CLI cases, 205 sessions and 1,251 extra requests.
  All 23 packages (5,730 passes, 489 inherited skips), eight Kotlin
  reports and the server comparison matched.
- [x] Replace reflection and the last internal helpers. The compiler still
  copies, compares and prints values whose type is known only while running.
  The [inspector](../compiler/inspect) reads them through the shared type tables
  in 673 lines. It fails on a mismatched type instead of reading the memory.
  The checker's three tree copies share [one function](../compiler/check/trees.blood)
  and syntax comparison walks trees without building field names. Calls
  chosen by a type's method table are gone, along with 13 type tags used
  only by reflection. A [native test](../compiler/inspect/inspect_test_.blood)
  covers type identity, map order and updates, nil slices and values that
  contain themselves. The workspace check, 95 native and 44 Python tests
  and both release builds passed. Lint exited 1 with 201 inherited warnings,
  down from 204. All 46 CLI cases, 205 sessions, 1,251 extra requests, 23
  packages (5,730 passes, 489 inherited skips), eight Kotlin reports and
  the server comparison matched. The file tree suite passed 11 cases,
  including the new one. The Blood sources
  went from 647,134 to 643,834 lines.

### Remaining storage and runtime work

- [x] Follow the remaining traced values across the flag parser, test
  registry, checker caches, canonical types and saved callbacks. They keep
  their roots because the server uses them after a collection. It
  [collects between requests](../compiler/cmd/kc/serve.blood) with only the
  session, its library cache and package variables alive. The
  [retention](../compiler/analysis/retain_test_.blood) and
  [reuse](../compiler/analysis/ka/retain_test_.blood) tests collect twice,
  look the same symbols up again and require the same IDs. The
  [sharing test](../compiler/parallel/sharing_test_.blood) covers recovery and
  the [server check](#server-checks) bounds growth over 24 requests.
- [x] Remove the general radix codecs, decoder errors and their dispatch
  entries (G-3). Two encoders still had callers. The verifier builds
  lowercase hex cache keys and the compiler uses seven URL-safe Base64
  characters in Kotlin JVM method names. [Both operations](../rt/binary/keys.blood)
  matched the previous bytes on 32,768 inputs. Dedicated tests replace
  the removed encoder and decoder tests. All 71 native and 44 Python tests,
  checking and both release builds passed. Seven focused packages passed
  106 cases with two inherited skips. The 46 CLI comparisons, 205 server
  sessions and 1,251 additional protocol cases matched. Lint still exits
  1 with 324 inherited warnings.
- [x] Close the open findings on recovery (third review G-2, fourth review
  A-2, A-3 and G-3). A one-time initializer that panics now keeps the panic
  in its [completion word](../compiler/parallel/once.blood) and every later
  reader panics with the same value. The new check failed on a verifier
  with only the test changes ("later readers get the same panic") and passed
  12 consecutive runs after the fix. A probe that returns without a panic
  wakes its caller and counts as a failure. The lint benchmark submits
  its jobs like production code and callback 1019 is gone. The workspace
  check, 96 native and 44 Python tests and both release builds passed. Lint
  exited 1 with the same 201 inherited warnings. All 46 CLI cases, 205
  sessions, 1,251 extra requests, 23 packages (5,730 passes, 489 inherited
  skips), eight Kotlin reports and the server comparison matched.
- [x] Retire the entries of the shared tables that have no users. The
  compiler's index (`blood show --callers`) lists the callers of every
  function, and walking it from both release entry points left out about
  1,100. Callback numbers repeat between signatures, so matching a number
  isn't enough. 544 cases in dispatchers still in use had no creator left.
  In 531 the function that made the closure now calls it directly, twelve
  belonged to functions with only specialized copies left, and one called
  a method that no type has. A second table repeated the 1,460 names in
  the type table. Another 446 struct types, 1,086 tag names and 2,954
  literals had no mention left.
  Numbers and offsets of surviving entries didn't change. What remains has
  a caller in the CLI or the verifier, and Blood can't store a closure, so
  saved callbacks still need [numbered dispatch](../compiler/gen/call.blood).
  The workspace check, 93 native and 44 Python tests and both release
  builds passed. Lint exited 1 with the same 201 inherited warnings. All 46
  CLI cases, 205 sessions, 1,251 extra requests, 23 packages (5,730
  passes, 489 inherited skips), eight Kotlin reports and the server
  comparison matched.

  | Lines | Fourth delivery | Now |
  | --- | --- | --- |
  | `compiler/gen` | 88,411 | 83,037 |
  | `compiler/lit` | 32,935 | 29,981 |
  | `compiler/anon` | 4,218 | 1,503 |
  | `compiler/typeid` | 1,484 | 378 |
  | Other `types.blood` files | 54,701 | 47,012 |
  | `rt` | 12,857 | 11,344 |
  | All Blood sources | 648,409 | 621,941 |

- [x] Check the Linux pthread stack guard and concurrent output (A-5
  and A-6). Both tests failed on Linux before the fix. A traced worker
  requested a 4 KiB guard instead of 64 KiB. Both stack paths now require
  a 64 KiB guard. The last worker rechecks pending bytes before parking,
  including a buffered write by a second thread after the first flush.
  All 26 runtime tests passed on Linux. The guard test inspects pthread
  attributes and does not deliberately exhaust the stack.
- [x] Remove the parts of the runtime that nothing uses: file watching,
  sockets, named pipes, terminal and user queries, the test clock, signal
  handlers and process replacement, with their 37 foreign functions. Three
  native tests covered only deleted code. In the same index every other
  runtime function has a caller, apart from helpers of the native tests.
  The collector stays for the server, helper threads for recovery and the
  scheduler for compile workers. Five signals, with their default action
  and ignored, and a closed output pipe end the server and the CLI the
  same way as on the fourth delivery.
- [x] Fix what the review of this delivery found (A-2 and G-1 to G-5). Two
  [readers](../compiler/byteio/reader.blood) had become one word smaller
  than the shared type table says, so reading one through the table
  returned the next object's memory. We then compared the size of every
  type that still has a name with its table entry. A [third
  reader](../compiler/streams/input.blood) from an earlier delivery had
  the same fault. The [DEFLATE
  writer](../compiler/archive/deflate/encoder.blood) and the
  [checksum](../compiler/archive/checksum.blood) inside three archive
  types differ from their entries by design. Their sources record that
  limit. Nothing reads any of these through the table today. Workers could
  also crash while [looking up a pointer
  type](../compiler/inspect/types.blood) that another worker was adding.
  [TestInspection](../compiler/inspect/inspect_test_.blood) now covers
  both. The size check failed on every run without the fix, and the lookup
  crashed 4 of 12 runs. All 12 passed with both fixes. The Windows branch
  of the current directory test compares the whole path again.
- [x] Update the [source guide](INDEPENDENCE.md#where-to-edit) and
  [notices](../NOTICE.md). Repeat the shared checks and nine emulator
  launches and [record the final cost and memory](#final-4d-delivery).

## Shared checks for each delivery

Run focused tests during development. Before shipping changes to shared
compiler behavior run Blood tests, check, lint and both builds. Compare all
23 baseline packages (6,219 outcomes), the filetree integration test,
interop, sharding and the eight Kotlin reports.
Build all nine pinned debug apps locally with strict compiler accounting
and compare individual tests with the [reference](INDEPENDENCE.md#android-results).
Gallery has zero tests. Fail on any regression, missing case or fallback.
Keep generators, including KSP. Repeat launch checks for changes that can
affect generated apps and at phase close. Leave both held-out trials closed.
Keep the one-heavy-job limit, external storage and two-reviewer budget in
[the plan](PLAN.md#resources-and-delivery).

## Server checks

Build the CLI and set up the [verification environment](INDEPENDENCE.md#verification).
On macOS or Linux run the following from the repository root.

```sh
python3 tools/check_server.py
```

To compare versions, save the older release build outside the checkout
before rebuilding. Pass its path with `--baseline`. The test alternates
which compiler goes first. One process per version receives 24 requests.
Each compiles the [Gate 2 program](GATE2.md#warm-compiler-measurements)
into a fresh directory. It requests four workers, targets JVM 17 and uses
the Kotlin 2.5.0 standard library. Every output must run with JVM verification
and print the reference checksum. Timing ends on receipt of the reply,
including collection. Running the program is outside the timed interval.

Discard three warm-ups. Record median wall time, process CPU and peak RSS
sampled at request boundaries and every 5 ms. The candidate fails if any
later peak exceeds the largest of requests 4 through 6 by more than 64 MiB.
That allows allocator variation but catches even one more request's worth
of growth on the starting binary. Increase `--rounds` to check a longer run.
The check also compiles and runs a 301-file program twice in a fresh server
and sends a batch with changing classpaths, diagnostics, blank lines and
an unterminated last request. Two JARs supply different values for the
same Kotlin constant. A single cache slot must handle hits, eviction and
reloading. Each client must print the correct value. Invalid JSON must
terminate a separate server.

Send a malformed file 24 times, compare both diagnostics on every reply,
then fix the source and require a class file from the same server. Sample
the thread count after each error. Allow eight threads above the largest
of the first six samples to accommodate scheduling and asynchronous exits.
The runtime tests also check frame retention, delayed worker shutdown and
output still in progress when collection starts.

### Measurements

The Phase 3 binary failed the 24-request check. Peak RSS climbed from
286 MiB to 2,129 MiB and rose by 1,438 MiB beyond the warm-up allowance.
The initial traced implementation failed the large case with the old
1 GiB arena. The revised compiler passed both sizes. It also passed
the buffered protocol checks and all 6,219 original package outcomes.

In the first alternating comparison warm growth measured 996 MiB for
Phase 3 and 2.5 MiB for the revised compiler. Median warm wall times were
144 ms and 358 ms respectively. The host was busy and both processes lost
resident pages late in the run. Keep this trial separate from repeat runs.

The repeat run after the worker fixes used the Phase 3 release
(`c84256addc39`) and the 4a release (`2e7dae96b5b8`) on the same busy
Apple Silicon host. Both identifiers are SHA-256 prefixes of executables.
Here are the medians for the 31-file program. Memory is in MiB.

| Mode | Version | Wall (ms) | CPU (ms) | Peak RSS | Growth after warm-up |
| --- | --- | ---: | ---: | ---: | ---: |
| Server | Phase 3 | 122 | 374 | 938 | 879.2 |
| Server | 4a | 358 | 748 | 764 | 1.8 |
| Fresh process | Phase 3 | 234 | 491 | 285 | — |
| Fresh process | 4a | 257 | 527 | 285 | — |

For fresh processes, use the same program, four workers, classpath and
target. Omit `-serve`, alternate order for eight pairs, discard two pairs
and measure process start through exit. Take CPU and peak RSS from
`wait4`. Verify each output on the JVM separately.

The server paid for collection on each request. Its first peak rose from
287 to 711 MiB, while its largest sampled peak over 24 requests fell from
1,572 to 766 MiB. The 301-file program reached 3,234 MiB on its second run.
The syntax test saw six threads after every error and compiled the fixed
file. Use these numbers as a baseline. Other work on this host affected
both wall time and resident memory.

### Limits

The collector reuses freed blocks. Resident memory can stay at the largest
request's working set. Changes to sources and cached libraries can raise it.
The test establishes a bound only on the fixed workload. The virtual arena
holds 9 GiB of traced blocks, with a 1 GiB limit per block. Metadata and
worker stacks are separate. A request that exceeds capacity fails. Keep
one process per invocation for Gradle and the conformance harness.

The server still uses compatibility adapters for JSON, I/O, panic cleanup
and library ownership. Retire those with the CLI and driver. Its session
and current reply are explicit roots. Workers must finish before sweeping.
During a sweep the scheduler is locked. Between sweeps workers only remove
blocks from size-specific free lists, so a reused block cannot reappear at
the head until the next sweep. The signal watcher gets its private buffer
before the compiler starts.

The first attempt to expand the arena exposed a false reference. A 64 KiB
classpath filter contained a bit pattern matching a handle 512 bytes into
a live-looking block. That block kept a discarded function declaration
reachable. The unmodified `analysis/TestSessionRetained` caught it on
three consecutive runs. With the filter in a byte slice the same test
passed three consecutive runs. The slice pointer keeps the buffer alive.
The collector skips its byte payload. Keep checking the original retention,
classpath and weak-reference cases when changing the heap layout.

### Worker lifetime

The first version lost finished replies when a joined worker took over
100 ms to park. Collection now waits until the scheduler confirms it is
safe. A final flush must complete before a worker joins the idle list.
A test holds the output lock to exercise this ordering.

A recovered syntax error used to park a helper on a word in a recyclable
catch object. Its thread and frame roots outlived the request. The first
24-error run rose from 9 to 78 threads. In a traced scope a helper now
clears its frames and scratch space, returns its block to the scheduler
and exits. On Linux, pthreads own new traced workers' stack mappings.
Single-shot processes still park untraced helpers on their own thread
blocks until process exit.

The scheduler has no deadline for a genuinely stuck worker. Timeouts
belong to the client. Keep monitoring thread and memory use on new error
paths. Remove obsolete trace literals with the shared offset tables in
4d so that this change leaves unrelated offsets intact.

## 4a verification

Checked the release from `60bea43` with Blood 0.0.22 and Kotlin 2.5.0.
The compiler and verifier built without Go. Native tests (24), workspace
checking and Python tests (44) passed on macOS and Linux x86-64. Lint on
macOS still reports 762 unused locals and four sleeps in tests. Windows
was not exercised.

The Linux test commands took 63 seconds on two CPUs before CI. Use a
short, private temporary directory. Blood adds its own directory and a
process-specific name to the socket path. The first run exceeded the
Unix socket path limit. A long path reproduced the failure and a short
path passed with caching disabled. The workflow uses the runner's
temporary directory.

The standalone Linux release also reported Kotlin 2.5.0. On Linux
the server held at five threads over 24 malformed requests, then emitted
the corrected class. This smoke test ran without a JDK. The JVM,
compiler suites and Android checks ran on macOS.

The macOS verifier matched all 6,219 package outcomes (5,730 passes and
489 skips), 22 interoperability cases and the four sharding cases. Every
one of the eight Kotlin reports matched byte for byte. The box inventory
included 7,329 passes and 411 skips. The diagnostics inventory included
11,608 cases, with the same 708 skips and
[known differences](BASELINES.md#jetbrains-test-data).

### Android

All nine pinned debug variants built with the same Blood executable.
The Gradle checks rejected fallback and stale classes. The audit matched
486 fresh Kotlin tasks, 12,054 source inputs, 207 unit-test tasks and
17 APKs including splits. Each app's results matched the
[Phase 3 table](INDEPENDENCE.md#android-results). Eight apps produced
byte-identical APKs. Mihon's build embeds the time.

There were 15,144 passes, 19 skips and five existing failures. The two
Tasks timestamp assertions matched the Kotlin 2.5.0 reference. All three
Now in Android screenshots matched the saved failure images byte for
byte. Gallery has zero unit tests. Neither held-out trial was repeated.

One APK per app opened to the expected first screen on Android 16 with
no startup crashes in the logs. Wikipedia used its explicit activity.
Mihon needed a second launch after the device helper failed to close it.
Only Blixt's regtest APK needed a clean reinstall. It reached the peer
prompt. No wallet was created. These checks cover startup only.

## 4a review

Claude Opus 5.6 and Gemini 4 Neon reviewed the source on high. Both
requested changes in the first round and approved `60bea43` in the
second. A denotes Claude and G denotes Gemini.

| Findings | Outcome |
| --- | --- |
| A-1, G-3 (P2) | Wait for a safe collection point and finish output before reporting a worker idle. Both regression tests failed before the fixes. |
| G-1 (P1), A-2 (P2), A-3 (P3) | Release traced recovery helpers and prevent waiting on recycled catch storage. Check both retained frames and repeated syntax errors. |
| G-2 (P1), G-5 (P3) | Set the runner's temporary directory and isolate the benchmark's subprocesses. |
| G-4 (P2), G-6 (P3) | Exercise both JARs and directories and document which bytes the collector skips. |
| A-4 (P3) | Retire obsolete trace strings with the shared tables in 4d. |
| A-5, A-6 (P3) | Revisit the Linux stack guard and output arriving during the last worker's flush with the scheduler work. |

The last two runtime follow-ups concern extreme stack exhaustion on a
pthread-managed stack and a possible delay in flushing concurrent output.
The server waits for idle workers before writing its reply. The compiler
also flushes on process exit. The current tests do not simulate stack
exhaustion or output arriving in that final scheduling window.

## 4b verification

On macOS we built the CLI (`0464a1151ec7`) and
verifier (`ea91ce5ad1b3`) at `79e29cd` with Blood 0.0.22 and no Go.
The identifiers in parentheses are executable SHA-256 prefixes.
The builds took 101 and 103 seconds. Sampled process-tree RSS peaked
at 6,849 and 6,099 MiB.
All 42 native tests, workspace checking and 44 Python tests passed.
Lint exited with the same 766 warnings as 4a after normalizing source
positions. There were 762 unused locals and four sleeps in tests.

On Linux x86-64 the same 42 native tests, workspace check and 44 Python
tests passed in 72 seconds on two CPUs. The release verifier passed all
ten cases in the integer, JVM string, concurrent table and feature flag
packages, then ran the concurrent case 20 more times successfully. The
full suites ran on macOS. Windows was not exercised.

The macOS verifier matched 5,730 passes and 489 skips across all
23 packages. All 22 interoperability cases and four sharding cases passed.
The eight Kotlin box and diagnostics reports matched byte for byte.

### JVM and diagnostics

Against the 4a release, 18 probes matched exit status, both output
streams and every emitted file. They covered byte offsets, Unicode,
overload selection, feature flags and conformance directives. For the
21-version constructor, `javap -s` confirmed the final Boolean parameter
was restored. Both class files were identical at 18,087 bytes.

Another 36 probes used 22 to 121 distinct versions with a comparison
cycle. All 12 constructors with distinct parameter types and five of
the 12 with repeated types produced identical class files across the
two releases. The remaining seven produced the same JVM clash diagnostic.
Both releases rejected all 12 shuffled lists with the same version
ordering errors. These checks compare releases.

### Phase 5 follow-up

JetBrains Kotlin 2.5.0 rejected the 21-version example and all 12 mixed
lists for an earlier reason. The last version is lower than a previous
one. This smaller case reproduces the difference on JVM 17.

```kotlin
@file:OptIn(ExperimentalVersionOverloading::class)
class PairProbe(
    @IntroducedAt("1-sp") first: Int = 1,
    @IntroducedAt("1.0-alpha") second: Boolean = false
)
```

Both 4a and 4b accepted this source and emitted identical classes.
Before changing the comparison, pin the JetBrains diagnostic on the
second parameter, cover the inverse order and recheck generated
descriptors for valid lists. Keep the migration comparison separate
from the Kotlin compatibility test.

### Source size

Counting all tracked `.blood` files including tests, 4a had 846,303
lines and 4b has 845,363. The concurrent table package fell from 1,090
to 223 lines. The remaining `compiler/go` library accounts for 152,167
lines. Native replacements and their tests contribute to the final size.

### Server

This run alternated the two releases using the [server checks](#server-checks).
The table gives medians after three warm-ups on a busy Apple Silicon host.

| Release | Wall (ms) | CPU (ms) | Peak RSS (MiB) | Growth after warm-up (MiB) |
| --- | ---: | ---: | ---: | ---: |
| 4a | 341.2 | 718.3 | 755.9 | 3.0 |
| 4b | 327.4 | 710.0 | 726.7 | 2.6 |

All 24 outputs per release ran on the JVM. The 301-file case peaked at
3,262 MiB. The server held at six threads after each of 24 syntax errors
and compiled the corrected source. Buffered requests, changing libraries,
invalid JSON and EOF passed. Treat these timings as one comparison under
load. Repeat before drawing performance conclusions.

### Android verification

All nine [pinned debug variants](INDEPENDENCE.md#android-results) built
with one 4b binary. The audit matched 486 fresh Kotlin compilations,
12,054 source inputs, 207 unit-test tasks and 17 APK outputs. Separate
negative checks rejected fallback, missing or active KSP generation
during compiler substitution and unsupported redaction. The app builds
used their usual generators.

The 15,168 individual results matched Kotlin 2.5.0 and Phase 3. There
were 15,144 passes, 19 skips and five baseline failures. The two Tasks
timestamp assertions matched. All three Now in Android failure images
were byte-identical to the saved images. Gallery has zero unit tests.

Each app opened to its expected first screen on Android 16. The crash
log stayed empty during startup. Wikipedia used its explicit activity.
Only Blixt needed a clean regtest reinstall. The device helper reported
a session conflict, so ADB reinstalled that APK and the helper opened
it to the peer prompt. No wallet was created. The checks cover startup.
Neither held-out trial was repeated.

Seven apps produced the same APK bytes as in Phase 3. Mihon embeds
build time. Blixt's APK hash also changed. A fresh build with the
reproduced 4a executable matched its original APK. Comparing that
build to 4b found all 1,714 class files, 19 Kotlin module files and
28 DEX files identical. Of 1,297 APK entries, only `resources.arsc`
changed. The Android resource dump differed in one string,
`react_native_dev_server_ip`, set by the React Native Gradle plugin.

## 4b review

Claude Opus 5.6 and Gemini 4 Neon approved `79e29cd` in round three.
Both used high reasoning effort. They reviewed the initial migration
at `f6f39fc` and its first corrections at `9ace9cb`.
The long-list case came from testing a limit raised in round two.

| Finding | Resolution |
| --- | --- |
| A-1 | Reproduced false JVM clashes in a constructor and a function. Deduplicate equivalent versions before sorting. |
| A-2 | Reproduced a changed JVM descriptor on a long list. Preserve comparison order even when versions form a cycle. |
| G-1 | The scalar probe and native test confirmed replacement with U+FFFD for both -1 and 0x110000. |
| G-2 | Count UTF-16 units without allocating a vector in all three length-only callers. |
| G-3 | Document the infallible hashing and equality requirement. Add recovery before using a key that can panic. |

## 4c verification

The release builds at `722e723` used Blood 0.0.22 and Clang without
Go on the path. On Apple Silicon the CLI (`39823ad15012`) built in
119 seconds and the verifier (`e7936e4f39a8`) in 123 seconds. The
identifiers are SHA-256 prefixes of the executables. Sampled peak
process-tree RSS was 7,713 and 7,689 MiB respectively.

All 47 native tests ran without cached verdicts. The workspace check
and 44 Python tests passed. Lint exited with the same 766 warnings as
4b after normalizing line and column numbers. These were 762 unused
locals and four sleeps in tests. On Linux x86-64 two CPUs ran the same
47 tests, workspace check and Python tests in 111 seconds. The Linux release
verifier passed 14 cases across integers, JVM strings, the concurrent
map, language features and types, then passed the concurrent cache
test 20 more times. The full comparison ran on macOS. Windows was
not exercised.

### Compiler comparisons

Across the 23 compiler packages we matched all 5,730 passes and 489
existing skips. The 22 interoperability and four sharding cases passed.
All eight Kotlin box and diagnostics reports matched byte for byte.

The CLI matched the 4b release in 34 comparisons of exit status,
both output streams and emitted file bytes. Cases included byte
positions, malformed input, Unicode, overloads, version ordering,
feature flags, command-line parsing and startup. The verifier still
registers its test flags. Its release entry passed the 29 conformance
cases and the ten integer, string, feature flag and concurrent map cases.

### Size and remaining dependencies

All tracked Blood source, including tests, fell from 845,363 lines to
743,486, down 101,877 lines (12.1%). The 20 compiler directories in
the 4c checklist fell from 543,363 lines to 474,133. The biggest
individual reductions were in the checker (41,410 lines) and in
`compiler/go` (32,877 lines). The latter still has 119,290 lines.

The collector still owns shared objects, including canonical symbols,
tree nodes, saved callbacks and mutable lookup tables. A typed view
borrows this storage. Ordinary Blood scope exit releases scratch
frames and runs deferred callbacks. Recovery still uses the runtime
unwinder. Removing these dependencies requires migrating both sides of
each remaining library, dispatcher and storage boundary in 4d.

### Server checks on 4c

The [alternating comparison](#server-checks) ran 24 requests per process.
These medians exclude three warm-ups. All outputs ran on the JVM.

| Release | Wall (ms) | CPU (ms) | Peak RSS (MiB) | Growth after warm-up (MiB) |
| --- | ---: | ---: | ---: | ---: |
| 4b | 303.4 | 669.1 | 731.1 | 3.1 |
| 4c | 300.5 | 651.6 | 725.0 | 3.7 |

The earlier comparison before the seven guard changes measured 317.9 ms
for 4b and 332.9 ms for 4c. The runs under load disagree on which
compiler was faster. The 301-file run peaked at 3,263 MiB. The server
recovered after 24 syntax errors. It started and finished that sequence
with six threads, briefly reaching seven. Buffered requests, library
changes, diagnostics, invalid JSON and EOF passed.

### Android checks on 4c

All nine [pinned debug builds](INDEPENDENCE.md#android-results) used
one release CLI. The audit matched 486 fresh Kotlin tasks, 12,054 file
inputs, 207 unit-test tasks and 17 APK outputs including splits. The usual
generators stayed enabled. Separate controls caught a successful Gradle
run with two compiler fallbacks, missing generation and unsupported
plugin settings.

We compared every test and assertion with both the JetBrains Kotlin
2.5.0 reference and 4b. The same 15,144 cases passed, 19 were skipped
and five failed. Both [Tasks](BASELINES.md#tasks) timestamp failures
matched. All three [Now in Android](BASELINES.md#now-in-android)
failure images were identical to the reference. Gallery has zero
unit tests.

Seven apps produced APKs identical to 4b. Mihon embeds the build time.
For Blixt every class file (1,714), Kotlin module file (19) and DEX
file (28) matched 4b. Only `resources.arsc` differed among 1,297 APK
entries.

These are individual Gradle runs including tests. The peak is the
sampled resident memory of the launched process tree. Separate daemons
can fall outside that tree. In particular, Element X measured 9,146 MiB
here and 5,214 MiB in 4b. The sample does not isolate compiler memory.

| App | Kotlin tasks | Wall (s) | Peak (MiB) |
| --- | ---: | ---: | ---: |
| Mihon | 20 | 46.72 | 4,605 |
| Wikipedia | 4 | 96.96 | 5,371 |
| LibreTube | 2 | 26.01 | 3,593 |
| noah | 2 | 60.85 | 5,716 |
| Fossify Gallery | 1 | 22.13 | 3,727 |
| Blixt Wallet | 19 | 159.75 | 7,325 |
| Now in Android | 49 | 97.08 | 5,591 |
| Tasks | 18 | 161.01 | 5,949 |
| Element X | 371 | 563.14 | 9,146 |

All nine apps reached their first screen on Android 16 with an empty
startup crash log. Wikipedia used its main activity. The device helper
reported a session conflict when reinstalling Blixt. We reinstalled
only the regtest APK with ADB, then opened it through the helper to
the peer prompt. We stopped before creating a wallet. The checks cover
startup only. Neither held-out trial was repeated.

## 4c review

Claude Opus 5.6 and Gemini 4 Neon both approved `722e723` in the
first round at high reasoning effort. Both reviews were static. They
covered layout and capture consistency, frame slots, aliasing, recovery,
syntax dispatch, job lifetime, removed specializations and startup.
The release checks above ran on that same source revision.

Claude's A-1 requested updating the resume point once verification
finished. The phase-closing commit updates the [checklist](TODO.md).
Neither review identified a blocker or a correctness change.

## CI budget

The [Linux workflow](../.github/workflows/ci.yml) runs native tests,
type-checks the full workspace and tests both sets of Python tools. It
uses one standard Linux runner with a five-minute timeout, a checksummed
Blood archive and read-only repository access. It keeps only the latest
waiting push. Documentation and license changes alone do not start it.
There was no active workflow at the Phase 3 baseline.

Keep release linking, the package and conformance comparisons, server
measurements and Android work local. The workflow checks the compiler
source. It does not link the CLI or prove Linux app support. Record the
job time and runner minutes after each code push. Investigate increases
before extending coverage or changing runners.

The [first code push](https://github.com/smolcars/bloody-kotlin/actions/runs/51652430061)
at `f15c7a7` passed on one Ubuntu 24.04 runner. GitHub recorded 59 seconds
from workflow creation to completion and 56 seconds of job time (0.93
runner minutes). Checkout and tool installation took two seconds each.
Native tests and workspace checking took 47 seconds. The Python tests
took one second. Use this run as the cost baseline.

### Phase 4b CI

The [4b push](https://github.com/smolcars/bloody-kotlin/actions/runs/51664322069)
at `a37e873` passed in 64 seconds, with 60 seconds of job time
(1.00 runner minute). That is five seconds more elapsed and four
more on the runner than 4a. Coverage increased from 24 to 42 native
tests. Both runs executed all native tests and 44 Python tests.

Log timestamps put native testing at 11.2 seconds for 4a and 12.3 for
4b. Workspace checking took 35.5 and 39.7 seconds. Checkout and Python
test times were unchanged to the nearest second. Tool installation
rose from two to three seconds. These are single runs on separate hosts.

On Apple Silicon we ran `blood test` then `blood check` with four
workers in a fresh source directory and private cache for each pair.
We ran the sequence 4a, 4b, 4b, 4a twice. All tests executed each time.
These are the medians from `wait4` and
a monotonic wall clock. Peak RSS is for each Blood process.

| Step | Version | Wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | 4a | 6.20 | 14.15 | 3,078 |
| Native tests | 4b | 6.68 | 14.82 | 3,050 |
| Workspace check | 4a | 16.95 | 42.45 | 5,748 |
| Workspace check | 4b | 15.87 | 40.31 | 5,740 |

The extra test time was also visible locally. The longer workspace
check did not reproduce. Keep the original 56-second runner baseline
and compare the next required code push before changing the workflow.

### Phase 4c CI

The [4c push](https://github.com/smolcars/bloody-kotlin/actions/runs/51678661840)
at `6654c54` passed in 81 seconds, with 78 seconds of job time
(1.30 runner minutes). This is an 18-second regression against 4b and
22 seconds above the original budget. The job ran all 47 native tests,
workspace checking and all 44 Python tests. From the step logs, native
tests took 12.4 seconds compared with 12.3 in 4b. Workspace checking
rose from 39.7 to 55.5 seconds.

We repeated the local 4b measurement protocol with 4b, 4c, 4c, 4b
twice, four workers and a fresh source directory and cache for each
pair. All 42 or 47 tests executed on each run. The medians confirm the
increase in both check time and CPU use.

| Step | Version | Wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | 4b | 5.91 | 13.68 | 3,063 |
| Native tests | 4c | 5.88 | 13.78 | 3,111 |
| Workspace check | 4b | 14.50 | 37.05 | 5,774 |
| Workspace check | 4c | 20.45 | 53.55 | 5,788 |

To locate the change we ran `blood check --self-profile` on separate
fresh copies. Checking took 15.48 seconds at `704ea0a`, 20.81 after
typed field layouts at `a476300`, 21.21 at `cff6bb0` and 21.69 at
`722e723`. The time Blood attributed to constant evaluation
(`bake`) rose from 1.46 to 12.80 seconds across the field change.
Those totals include parallel work. Each profile is a single run.

A local cache trial transferred the 512 MiB workspace store from
`f762896` into a fresh checkout of `722e723`. Both ran all 47 tests.
The changed-source check took 24.49 seconds before accounting for
cache transfer, compared with 20.42 for the original clean check.
A separate invalid return type in a disposable copy was rejected.

We also ran the usual order, the reverse twice, then the usual order
on four fresh copies of 4c. Putting the workspace check first moved
the median combined time from 26.4 to 26.2 seconds and raised median
check RSS from 5,816 to 6,986 MiB. Keep the existing order and checks.

### Field evaluation in 4d

We kept the owner and value types on all 5,104 field selectors and
changed each constant into an inline function. Two rounds of constants,
functions, functions, constants used fresh workspaces and caches with
four workers. All 47 tests ran on each copy. The median workspace check
fell by 4.54 seconds. All 34 CLI comparisons with 4c also matched.

| Step | Fields | Wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | Constants | 6.03 | 13.88 | 3,082 |
| Native tests | Functions | 5.94 | 13.78 | 3,095 |
| Workspace check | Constants | 20.56 | 53.81 | 5,829 |
| Workspace check | Functions | 16.02 | 40.58 | 5,653 |

A separate release check found a cost the workspace timing missed. On
30 generated files the warm server median was 0.324 seconds on 4c and
0.435 at `07ba316`. Adding `@inline(always)` to both `first_field` and
`after_field` reduced the CLI from 51,141,338 to 37,962,627 bytes.
Twelve alternating requests per process compared those two 4d binaries.
The JVM returned the expected checksum after each compile.

| Field helpers | Wall (s) | CPU (s) | Peak RSS (MiB) | Growth after warmup (MiB) |
| --- | ---: | ---: | ---: | ---: |
| Default | 0.4155 | 0.8440 | 736.3 | 2.3 |
| Inlined | 0.3522 | 0.6311 | 764.7 | 3.1 |

The wall, CPU and peak values are warm medians. Peak memory rose in this
pair. The next 24-request comparison, after replacing the test registry,
measured 0.3182 seconds wall, 0.7357 CPU and 725.2 MiB on 4c and
0.3095 seconds wall, 0.6950 CPU and 722.8 MiB here. Growth after warmup
was 2.6 and 5.4 MiB respectively.

### Byte operation test cost

The first 58-test run with a byte scan test under the compiler took
61.88 seconds and peaked at 8,163 MiB on a fresh Mac copy. Separating
the code that reports compiler errors still took 54.13 seconds.
The scanner needs only runtime operations. Moving its implementation
and test to the runtime keeps the test in the same workspace suite.
Two clean runs took 8.08 and 6.32 seconds, both under 3,100 MiB and
with all 58 tests executed. The second included the regression checks
for an allocated empty result and exact replacement capacity.

### Review of the first 13 commits

Claude Opus 5.6 and Gemini 4 Neon reviewed `f212473..f14860f` at high
effort and approved. Claude reported no findings. Gemini found two P3s.

| ID | Resolution |
| --- | --- |
| G-1 | A new cursor test failed with an offset of −3. After growth compacts away a decoded rune, consume the undo operation without moving before the start of the buffer. Keep normal undo when the prefix is present. |
| G-2 | Removed the duplicated allocation-counter limitation from report logging. It remains on the allocation helper. |

Both Mac release binaries at `f14860f` passed the 34 CLI probes, 71
argument comparisons and six directory comparisons against 4c. The
23 packages matched on 5,730 passes and 489 skips. All 22 interop
checks, four shard checks and eight Kotlin reports matched. The server
passed diagnostics, input, classpath and thread checks. Other builds
overlapped the timings, so repeat the measurements on the next build.
The cursor regression raised the native total to 59, all passing.

### Directory and file review

Both reviewers approved `0ba0c7a` and confirmed the two earlier fixes.
These were the remaining low-priority findings.

| ID | Resolution |
| --- | --- |
| A-1 | Removed the ZIP stat and directory listing methods with no remaining callers, including the obsolete cursor and search helpers. Preserve the open-directory layout and the read, close and open interfaces still in use. |
| A-2, G-4 | Added a direct walk and copy test. A failed cache copy can otherwise be hidden by a successful recompilation. |
| G-3 | Marked the shared directory entry with an explicit C layout. Its file information remains at offset zero. |

Both reviewers confirmed the earlier fixes in round 3. Gemini reported
G-5 (P2). The new link test used a slash in its fixture even on Windows,
where link creation converts the target to host separators. An isolated
test ran the same fixture through the actual Blood conversion functions
with both separator settings. Equality failed for the backslash setting.
The fixture now uses the host spelling before link creation. The same
exact target comparison passed with both settings. The filesystem checks
run on macOS and Linux. Windows link creation has not been run.

In round 4 both reviewers approved `40dec40` and confirmed G-5 was
resolved. No open review findings remain for this delivery.

## 4d verification

The first delivery covers collections, text, command-line options, the
test harness, streams and directory operations. Through `40dec40` the
tracked Blood source including tests shrank by 42,014 lines, from
743,486 to 701,472. The remaining library under `compiler/go` accounts
for 73,146 lines, down from 119,290.
The name describes the API it implements. Both builds use Blood alone.

On macOS all 60 native tests and 44 tooling tests passed. A fresh
workspace check took 16.07 seconds. Lint still exits with 475 inherited
warnings, four sleeps in tests and 471 unused locals. No new warnings.
The CLI release build took 114.80 seconds and peaked at 7,626 MiB.
Its digest matched the previous build before the link fixture change.
The verifier took 127.49 seconds and peaked at 7,577 MiB. Both build
memory figures are sampled sums for the process tree.

The CLI matched 4c on 34 probes and six directory cases. All 71
argument and package comparisons across both executables matched.
The verifier passed the direct filetree test, 22 interoperability
checks and four sharding checks. The 23 baseline packages matched
on every outcome, including 5,730 passes and 489 expected skips.
The complete package run took 245.80 seconds. All eight Kotlin reports
matched the frozen results for 7,740 box and 11,608 diagnostic cases
in 214.70 seconds. The original [differences from JetBrains Kotlin](BASELINES.md#jetbrains-test-data)
remain part of that baseline.

Linux ran all 60 native tests and 44 tooling tests, checked the CLI and
verifier and built the release verifier. The direct filetree test and
14 cases covering integer conversions, the concurrent map, JVM strings,
language features and types passed. Twenty further runs of the concurrent
map test also passed. Removed the 3.2 GiB staging directory.

### Server checks on the first 4d delivery

We alternated 24 requests per release on the 30-file fixture, ran the
compiled program on the JVM each time and excluded the first three
requests per release from the medians.

| Release | Wall (ms) | CPU (ms) | Peak (MiB) | Growth (MiB) |
| --- | ---: | ---: | ---: | ---: |
| 4c | 317.5 | 664.6 | 766.9 | 2.2 |
| 4d | 316.2 | 659.7 | 763.8 | 3.0 |

The previous pair measured 336.4 and 343.5 ms respectively. The order
reversed between runs, so these measurements show no clear speedup.
Both larger compilations succeeded. Buffered input, diagnostics,
classpath changes, end of input and malformed JSON passed. The syntax
error check started with seven threads, ended with six and peaked at seven.

### Android checks on the first 4d delivery

All nine [pinned debug builds](INDEPENDENCE.md#android-results) used the
same release CLI. We verified the executable digest and fresh output on
all 486 Kotlin tasks covering 12,054 file inputs. The builds produced 17
APKs including splits. The usual generators remained enabled. Separate
probes confirmed that the audit rejects a successful build with two
compiler fallbacks, missing generation and unsupported plugin settings.

Across 207 unit-test tasks, every test and assertion matched the
JetBrains Kotlin 2.5.0 reference and 4c. There were 15,144 passes,
19 skips and five known failures. Both [Tasks](BASELINES.md#tasks)
timestamp assertions matched. The three [Now in Android](BASELINES.md#now-in-android)
failure images matched the reference byte for byte. Gallery has no tests.

Seven apps produced APKs identical to 4c. Mihon includes the build time.
Blixt matched on 1,714 class files, 19 Kotlin module files and 28 DEX
files. Only `resources.arsc` differed among the 1,297 APK entries.

Each row is one Gradle run including unit tests. The peak is sampled
resident memory across the launched process tree. Separate daemons may
fall outside the sample.

| App | Kotlin tasks | Wall (s) | Peak (MiB) |
| --- | ---: | ---: | ---: |
| Mihon | 20 | 51.05 | 4,336 |
| Wikipedia | 4 | 111.40 | 4,877 |
| LibreTube | 2 | 27.11 | 3,648 |
| noah | 2 | 62.80 | 4,245 |
| Fossify Gallery | 1 | 25.63 | 3,857 |
| Blixt Wallet | 19 | 169.76 | 6,093 |
| Now in Android | 49 | 99.98 | 5,111 |
| Tasks | 18 | 165.25 | 5,496 |
| Element X | 371 | 528.71 | 7,093 |

All nine apps opened on Android 16 with empty startup crash logs. We
checked the first screen only. Wikipedia opened through its main
activity. The device helper reported a session conflict for Blixt, so
we verified the session and reinstalled only its regtest APK with ADB.
It opened to the peer prompt. We stopped before creating a wallet.
Neither held-out trial was repeated.

### First 4d CI run

The [push at `4f49c19`](https://github.com/smolcars/bloody-kotlin/actions/runs/51702563574)
passed in 60 seconds. The job took 57 seconds (0.95 runner minutes),
down from 78 in 4c and one second above the original 56-second budget.
The workflow and worker count stayed the same. The logs show all 60
native tests ran, the workspace check passed and all 44 Python tests ran.

| Step from runner logs | 4c (s) | First 4d push (s) |
| --- | ---: | ---: |
| Native tests | 12.4 | 15.0 |
| Workspace check | 55.5 | 33.7 |

The first 4d push ran 13 more native tests. The [local field measurements](#field-evaluation-in-4d)
also show a shorter workspace check. These CI figures are single runs.
Recheck both steps on the next code push. Keep the original budget and
all checks.

## Second 4d delivery

### Scope and size

The signed range from `330b400` through `96acbaa` moves paths, file
handles, processes, binary operations, archives and compiler messages
into dedicated Blood packages. This includes the client and server,
the conformance harness and the analysis fixtures. See the
[package guide](INDEPENDENCE.md#where-to-edit) and
[per-operation comparisons](#remaining-library-work).

| Tracked Blood source, including tests | First delivery | Second delivery | Change |
| --- | ---: | ---: | ---: |
| `compiler/go` | 73,146 | 33,630 | −39,516 |
| Other Blood files | 628,326 | 642,093 | +13,767 |
| All Blood files | 701,472 | 675,723 | −25,749 |

This counts lines in tracked `*.blood` files. Moving code across the
package boundary accounts for part of the decrease in `compiler/go`.
The largest remaining packages are regular expressions (8,056 lines),
time (6,349) and formatting (4,451). The [runtime migration](#remaining-storage-and-runtime-work)
is still open.

### Compiler checks

On macOS, all 67 native tests ran from a fresh copy in 6.24 seconds.
Workspace checking took 14.17 seconds. Both Python suites passed all 44
cases. Lint reported 344 inherited warnings, down from 475. The CLI
release build took 109.61 seconds with a sampled peak of 8,241 MiB
across the process tree. The verifier took 117.23 seconds and peaked
at 8,434 MiB. These are single builds.

The CLI matched `330b400` on 34 general probes and 12 filesystem
cases. All 71 flag and package comparisons across the CLI and verifier
matched. The server matched on 205 protocol sessions and 1,251 extra
cases covering bytes, partial input and deep nesting.

The release verifier matched all 6,219 outcomes in the 23 baseline
packages, including 5,730 passes and 489 expected skips. Seven filetree
cases, 22 interoperability checks and four sharding checks passed.
The complete run took 236.29 seconds.

All eight Kotlin reports matched the frozen results for 7,740 box cases
and 11,608 diagnostics cases in 186.11 seconds. The box run had 7,329
passes and 411 skips. The diagnostics run rejected 5,719 invalid cases,
accepted 5,181 valid cases and skipped 708. The [original differences
from JetBrains Kotlin](BASELINES.md#jetbrains-test-data) remain.

### Linux checks on the second 4d delivery

A clean x86-64 run executed all 67 native tests. Workspace checking
and the 44 Python tests passed. The release verifier ran seven filetree
tests and ten additional tests for integer conversions, the concurrent
map, JVM strings and language features. All passed, including ten
extra repetitions of the child-process test and twenty of the
concurrent map test. We removed the 4.2 GiB test directory.

An earlier run failed to create a Unix socket. A trace showed a path
at the 107-byte limit, with a generated directory name under the
test root. We shortened the temporary path by two bytes. The same
test passed in the clean run and ten more times on its own. The
[verification guide](INDEPENDENCE.md#verification) explains the limit.
Windows paths and quoting have lexical tests only. We did not run
on Windows.

### Server checks on the second 4d delivery

Each release handled 24 requests for the 30-file fixture. We alternated
execution order, verified every result on the JVM and excluded the first
three requests per release from these medians.

| Release | Wall (ms) | CPU (ms) | Peak (MiB) | Growth (MiB) |
| --- | ---: | ---: | ---: | ---: |
| `330b400` | 314.0 | 655.6 | 764.8 | 3.4 |
| `96acbaa` | 311.1 | 650.3 | 762.1 | 2.8 |

The pair before the review fix measured 316.2 and 296.8 ms, with 764.2
and 721.1 MiB peaks. Those larger differences did not repeat. There
is no clear speed or memory win. Both 300-file compilations passed.
Buffered input, diagnostics, classpath changes, malformed JSON and
end of input passed. The syntax error exercise stayed at six threads.

### Review of the second 4d delivery

Claude Opus 5.6 and Gemini 4 Neon reviewed `330b400..f32f29f` at
high effort. Both used static inspection. Claude approved. Gemini
requested a correction to process cancellation.

- G-1. The verifier reproduced the retained cancellation wait after
  three failed starts. Start a separate channel round for the poll and
  recycle its wait record immediately. The regression checks the thread
  before a later blocking call can hide the problem.
- G-2. Keep the inherited dictionary behavior for now. Only a reused
  zlib reader with a supplied dictionary and an invalid stream lacking
  the dictionary flag can observe the difference. The JDK image
  reader opens a fresh stream with no dictionary. Record this case
  for the next change to dictionary support.
- G-3. The last general-purpose JSON consumer went away in `a89bd30`.
  Retire the unused text encodings with their error dispatch and type
  entries during [shared table cleanup](#remaining-storage-and-runtime-work).
  Keep the direct encoding tests until then.

Claude also noted an inherited ZIP limitation. A missing ZIP64
extra field can leave the sentinel for compressed size or header
offset in the directory entry. Neither reader changed that rule in
this migration.

Both reviewers approved `96acbaa` in round two. Both confirmed G-1
was resolved and accepted the two optional deferrals. No blocker or
substantive review finding remains.

### Android checks on the second 4d delivery

We rebuilt all nine [pinned variants](INDEPENDENCE.md#android-results)
from fresh output after the review fix. The release CLI from `96acbaa`
compiled all 486 Kotlin tasks, covering 12,054 file inputs. Normal code
generation stayed enabled. Three separate probes verified rejection
of fallback, missing generation and unsupported plugin options.

The 207 unit-test tasks recorded 15,144 passes, 19 skips and five
failures. Every outcome and assertion matched Kotlin 2.5.0 and the
first 4d delivery. The two [Tasks](BASELINES.md#tasks) timestamp
assertions matched. The three [Now in Android](BASELINES.md#now-in-android)
failure images matched the reference byte for byte. Gallery has no
unit tests.

Each row covers one Gradle build including unit tests. Peak memory
is the sampled sum across the local process tree. The last column
compares every APK, including splits, with the first 4d delivery.

| App | Kotlin tasks | Pass | Skip | Fail | Seconds | Peak MiB | Identical APKs |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 4,504 | 0 | 0 | 60.43 | 5,676 | yes |
| Mihon | 20 | 151 | 0 | 0 | 45.40 | 4,522 | no |
| Wikipedia | 4 | 514 | 0 | 0 | 95.80 | 5,431 | yes |
| LibreTube | 2 | 9 | 0 | 0 | 26.91 | 3,682 | yes |
| Fossify Gallery | 1 | 0 | 0 | 0 | 23.53 | 3,848 | yes |
| Blixt Wallet | 19 | 8 | 0 | 0 | 129.69 | 7,568 | yes |
| Now in Android | 49 | 170 | 0 | 3 | 93.52 | 5,320 | yes |
| Tasks | 18 | 4,757 | 3 | 2 | 155.29 | 5,574 | yes |
| Element X | 371 | 5,031 | 16 | 0 | 507.37 | 9,246 | yes |

Eight apps produced identical APKs. Mihon includes the build time.
Of the 17 APKs, we installed one per app. Blixt also matched on
1,714 class files, 19 Kotlin module files and all 1,297 APK entries,
including 28 DEX files.

All nine opened on Android 16. We checked the first screen and the
startup crash log for each app. Wikipedia opened via its main activity.
The device helper reported a session conflict during Blixt reinstall.
After matching the device and session, we reinstalled only its regtest
APK with ADB. It opened to the peer prompt. We created no wallet.
We left the two held-out apps untouched.

### Second 4d CI run

The [push at `7881979`](https://github.com/smolcars/bloody-kotlin/actions/runs/51725105727)
passed in 65 seconds. Its one job took 62 seconds (1.03 runner
minutes), five seconds longer than the first 4d push and six over
the 56-second budget. All 67 native tests ran, the workspace check
passed and both Python suites passed all 44 tests.

| Step from runner logs | First 4d push (s) | Second 4d push (s) |
| --- | ---: | ---: |
| Native tests | 15.0 | 21.8 |
| Workspace check | 33.7 | 28.0 |

The combined step went from 49 to 50 seconds. Setup, checkout and
installation together went from 5 to 10 seconds. The workflow,
runner type and worker count stayed the same.

To check for a source regression, we compared three fresh macOS
copies per version with four workers, reversing the order in the
middle pair. Each row shows the median of three runs.

| Step | Version | Wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | `330b400` | 6.10 | 13.79 | 2,924 |
| Native tests | `7881979` | 5.86 | 13.46 | 2,776 |
| Workspace check | `330b400` | 14.88 | 38.01 | 5,189 |
| Workspace check | `7881979` | 14.17 | 36.40 | 5,004 |

Median combined wall time fell from 20.95 to 20.07 seconds. The
native test slowdown did not reproduce locally. A single runner
comparison cannot isolate the cost of the seven additional tests.
Keep the budget and all checks. Recheck both steps on the next
code push.

## Third 4d delivery

### Numeric conversion and diagnostic output

From `8b2c06e` to `5fd4196`, the compiler moved numeric conversion,
bit operations, seeded samples, JVM name suffixes, diagnostic positions,
quoting, formatting and wrapped errors into Blood packages. The
[operation checks](#remaining-library-work) cover rounding, malformed
input, case selection, output bytes and error identity.

| Tracked Blood source, including tests | Second delivery | Third delivery | Change |
| --- | ---: | ---: | ---: |
| `compiler/go` | 33,630 | 22,764 | −10,866 |
| Other Blood files | 642,093 | 644,329 | +2,236 |
| All Blood files | 675,723 | 667,093 | −8,630 |

### Compiler checks on the third 4d delivery

A fresh macOS copy passed all 75 native tests in 6.00 seconds and
workspace checking in 14.69 seconds. Both Python suites passed all
44 cases. Lint exited 1 with 294 inherited warnings, down from 344.
The CLI release built in 113.06 seconds and the verifier in 121.60 seconds.
The sampled process trees peaked at 8,619 and 8,825 MiB respectively.
These are individual build measurements.

Both releases agreed with `8b2c06e` on the 71 flag and package probes.
The CLI matched on 34 general cases, 12 filesystem cases, 205 server
sessions and 1,251 extra protocol cases. The verifier matched on 14
fatal paths. Comparing the 23 packages took 237.01 seconds including
the ten filetree, 22 interoperability and four sharding checks.
All 5,730 passes and 489 expected skips matched, and all 36 additional
checks passed.

The eight Kotlin reports matched the frozen results in 188.26 seconds.
Box recorded 7,329 passes and 411 skips. Diagnostics rejected 5,719
invalid cases, accepted 5,181 valid cases and skipped 708. This retains
the [known differences](BASELINES.md#jetbrains-test-data).

### Linux checks on the third 4d delivery

The x86-64 machine ran all 75 native tests from a clean copy and
repeated the socket tests ten times. The workflow took 61 seconds
on two cores. Its second native run reused 30 results and executed
45 tests. Workspace checking and all 44 Python tests passed.
The release verifier with a test-only comparison probe ran 20 cases
across five packages. All passed. The 22 files containing 193,697
numeric results, 585,728 sample pairs and 10,283 formatting results
matched the arm64 run byte for byte. We did not run Windows.

### Server checks on the third 4d delivery

The 30-file fixture ran 24 times per release in alternating order.
The JVM checked every result. The medians exclude the first three
requests per process.

| Release | Wall (ms) | CPU (ms) | Peak (MiB) | Growth (MiB) |
| --- | ---: | ---: | ---: | ---: |
| `8b2c06e` | 312.5 | 653.5 | 760.7 | 3.7 |
| `5fd4196` | 290.6 | 628.2 | 721.1 | 2.3 |

The differences are within the variation seen across earlier runs.
The candidate also passed two 300-file compilations, buffered input,
diagnostics, library changes, invalid JSON and end-of-input checks.
The syntax error exercise stayed at six threads.

### Review of the third 4d delivery

Opus 5.6 and Gemini 4 Neon approved the eight signed commits through
`5fd4196` on the first pass. Both reviewed the source and checked the
formatter call replacements. Neither ran the builds. Opus confirmed
the removal of the old codecs (G-3 from the second delivery).

Gemini suggested a focused test for errors with typed nil receivers
(G-1) and a precise trace mask for the method recovery record if it
survives the runtime migration (G-2). The collector currently scans
every word in that record. The gate number may conservatively retain
an unrelated allocation until the call is released. Track these with
the remaining recovery work.

### Android checks on the third 4d delivery

The release CLI from `5fd4196` compiled 486 Kotlin tasks with fresh
outputs for the [nine debug variants](INDEPENDENCE.md#android-results).
The task records matched its binary digest and accounted for all 12,054
source inputs. The compiler, generator and plugin rejection probes
passed. The apps used their usual generators.

Across 207 unit-test tasks we compared every outcome and recorded
assertion with Kotlin 2.5.0 and the previous release. There were 15,144
passes, 19 skips and five known failures. The two [Tasks](BASELINES.md#tasks)
assertions matched and the three [Now in Android](BASELINES.md#now-in-android)
failure images were byte-identical. Gallery has zero tests.

The timings cover one build with unit tests. Memory is the sampled
process tree peak. The last column compares the APK set, including
splits, with the original second delivery run.

| App | Kotlin tasks | Pass | Skip | Fail | Seconds | Peak MiB | Identical APKs |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 4,504 | 0 | 0 | 61.14 | 5,579 | yes |
| Mihon | 20 | 151 | 0 | 0 | 47.73 | 4,516 | no |
| Wikipedia | 4 | 514 | 0 | 0 | 98.70 | 5,581 | no |
| LibreTube | 2 | 9 | 0 | 0 | 26.83 | 3,635 | yes |
| Fossify Gallery | 1 | 0 | 0 | 0 | 23.50 | 3,878 | yes |
| Blixt Wallet | 19 | 8 | 0 | 0 | 160.28 | 7,341 | no |
| Now in Android | 49 | 170 | 0 | 3 | 96.25 | 5,579 | yes |
| Tasks | 18 | 4,757 | 3 | 2 | 156.16 | 5,735 | yes |
| Element X | 371 | 5,031 | 16 | 0 | 504.95 | 9,225 | yes |

Six APK sets matched the preceding run byte for byte. We investigated
the other three separately.

- Mihon embeds the build time. We verified its generated debug field.
- Wikipedia's version name includes the date. The builds straddled
  midnight. A same-day rebuild with the previous compiler passed the
  same 514 tests and produced an identical APK.
- For Blixt, all 1,714 class files, 19 module files and 28 DEX files
  matched. Of 1,297 APK entries, only the resource table differed.
  We recovered the installed APK, verified its digest against the launch
  record and compared the two decoded tables. Only the React Native
  Gradle plugin's debug server address changed. The same-day rebuild
  with the previous compiler passed the same eight tests. A repeat
  build with the new compiler matched that APK byte for byte.

The builds produced 17 APKs. We installed one per app on Android 16.
All nine opened to the same first screens with empty startup crash
logs. Wikipedia opened via its main activity. T3 reported a session
conflict during Blixt reinstall. We verified the owner matched the
current session, reinstalled only the regtest APK with ADB and opened
it with the device helper. It reached the peer prompt. No wallet was
created. We left the two held-out apps untouched.

### Third 4d CI run

The [push at `edf8cd2`](https://github.com/smolcars/bloody-kotlin/actions/runs/51740254211)
passed in 67 seconds. The job took 64 seconds (1.07 runner minutes),
two seconds above the previous job and eight over budget. All 75
native tests executed. Workspace checking and all 44 Python tests
passed. We used the same workflow, runner and worker count.

| Step from runner logs | Second 4d push (s) | Third 4d push (s) |
| --- | ---: | ---: |
| Native tests | 21.8 | 13.6 |
| Workspace check | 28.0 | 37.8 |

Setup, checkout and installation took eight seconds. The combined
test and check step went from 50 to 52 seconds. To check how much
of this reproduced locally, we alternated three pairs of clean macOS
copies, reversing order in the second pair. Both versions ran every
native test, including the eight additions on the new version.

| Step | Version | Wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | `8b2c06e` | 6.07 | 13.49 | 2,767 |
| Native tests | `5fd4196` | 6.61 | 13.73 | 2,723 |
| Workspace check | `8b2c06e` | 14.46 | 36.88 | 5,030 |
| Workspace check | `5fd4196` | 14.86 | 37.51 | 5,002 |

Median combined time went from 20.42 to 21.68 seconds. The check
increased by 0.40 seconds locally. The 9.8-second increase in the
runner log did not reproduce at that scale. Two additional fresh
`blood check --self-profile` runs took 15.15 and 15.55 seconds.
Constant evaluation took 1.45 seconds in both. The cause of the
larger CI swing is unconfirmed. Keep the 56-second job budget and
check the effect of the Unicode tables on the next push.

## Fourth 4d delivery

### Unicode, patterns, clocks and shared state

From `4dd6e2d` through `22bc90f`, the compiler moved Unicode tables,
pattern matching, clocks, deadlines and synchronization into Blood
packages. The [operation checks](#remaining-library-work) cover every
code point, all fixed patterns, five time zones, timer shutdown and
publication by competing workers.

| Tracked Blood source, including tests | Third delivery | Fourth delivery | Change |
| --- | ---: | ---: | ---: |
| `compiler/go` | 22,764 | 3,964 | −18,800 |
| Other Blood files | 644,329 | 644,445 | +116 |
| All Blood files | 667,093 | 648,409 | −18,684 |

### Compiler checks on the fourth 4d delivery

A fresh macOS copy passed 91 native tests in 6.14 seconds and the
workspace check in 14.03 seconds. All 44 Python tests passed. Lint
exited 1 with 210 inherited warnings, down from 294. The release CLI
built in 127.94 seconds and the verifier in 123.21 seconds. Sampled
peak memory for the process trees was 8,269 and 8,493 MiB respectively.

Both releases agreed with the previous delivery on all 71 flag and
package probes. The CLI matched on 34 general cases, 12 filesystem
cases, 205 server sessions and 1,251 extra protocol cases. The verifier
matched on 14 fatal paths. The seven focused packages yielded 1,104
passes and five expected skips. The release verifier passed the
expanded worker test 12 times.

Comparison of all 23 packages took 236.42 seconds with a peak of
1,816 MiB. All 5,730 passes and 489 skips matched by name, including
subtests. Ten filetree, 22 interoperability and four sharding checks
also passed.

All eight Kotlin reports matched the frozen results in 179.42 seconds
with a peak of 1,714 MiB. Box recorded 7,329 passes and 411 skips.
Diagnostics rejected 5,719 invalid cases, accepted 5,181 valid cases
and skipped 708. The [known differences](BASELINES.md#jetbrains-test-data)
remain.

### Linux checks on the fourth 4d delivery

On x86-64 Linux the corrected build passed all 91 native tests,
workspace checking, 12 consecutive concurrency checks, the process
test and classpath retention. We used a release verifier with optimizer
level zero and link-time optimization off to limit memory on two cores.
Nine additional package comparisons matched all 1,172 passes. The
Linux setup used a JRE with wrappers for Java and javac and matching
JDK 21 source and module fixtures. We corrected a missing coroutines
JAR and reran the full checker package. The 855 checker cases passed
with no skips.

Windows checks covered cross-compilation to intermediate code only.
We did not run the compiler on Windows.

### Server checks on the fourth 4d delivery

Using the [server protocol](#server-checks), we alternated 24 requests
per compiler and excluded the first three. All JVM executions produced
the expected checksum.

| 30 files, warm medians | Wall (ms) | CPU (ms) | Peak RSS (MiB) |
| --- | ---: | ---: | ---: |
| Third delivery | 301.1 | 637.9 | 744.7 |
| Fourth delivery | 292.2 | 628.9 | 718.4 |

Peak growth after warmup was 2.8 MiB on the new compiler. The separate
300-file run, pipe and error checks passed. The thread count stayed
at six after syntax errors. Timings varied with host load. An earlier
comparison before the worker fix went the other way (339.5 and
352.7 ms). We draw no speed conclusion from these runs.

### Review of the fourth 4d delivery

Claude found a premature completion signal on fatal errors. We
[reproduced it](#remaining-library-work) before changing the dispatcher.
Claude and Gemini approved `22bc90f` in the second round. The
[remaining work](TODO.md) tracks the optional benchmark, recovered
initializer and test helper cases.

### Android checks on the fourth 4d delivery

These are single builds with unit tests. Memory is the sampled peak
of the process tree. The last column compares the complete APK sets
with the third delivery.

| App | Kotlin tasks | Pass | Skip | Fail | Seconds | Peak MiB | Identical APKs |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 4,504 | 0 | 0 | 60.92 | 5,691 | yes |
| Mihon | 20 | 151 | 0 | 0 | 45.43 | 4,630 | no |
| Wikipedia | 4 | 514 | 0 | 0 | 96.65 | 5,225 | yes |
| LibreTube | 2 | 9 | 0 | 0 | 26.87 | 3,485 | yes |
| Fossify Gallery | 1 | 0 | 0 | 0 | 22.80 | 3,826 | yes |
| Blixt Wallet | 19 | 8 | 0 | 0 | 157.76 | 6,673 | no |
| Now in Android | 49 | 170 | 0 | 3 | 94.62 | 5,481 | yes |
| Tasks | 18 | 4,757 | 3 | 2 | 161.54 | 5,737 | yes |
| Element X | 371 | 5,031 | 16 | 0 | 486.80 | 8,775 | yes |

The builds produced 17 APKs from 486 fresh Kotlin tasks covering 12,054
source inputs. The audit verified each compilation against the new
binary, including generated sources and unit tests. All 207 suites
matched the reference by test and assertion. The totals were 15,144
passes, 19 skips and five baseline failures. The three Now in Android
failure images matched byte for byte. Tasks had the other two failures.
Gallery has no unit tests.

Seven APK sets were identical to the third delivery. Mihon's debug
build includes a timestamp, which we checked in the generated source.
For Blixt, all 1,714 class files and 19 module files matched. Only the
resource table differed among 1,297 APK entries. All 28 DEX files
matched. A same-day comparison with the previous compiler passed
the same eight tests. We verified both APK digests and compared the
decoded tables. Only the React Native debug server address differed
across 33,955 lines.

We installed one APK per app on Android 16. All nine opened to their
previous first screens with empty startup crash logs. Wikipedia used
its main activity. T3 declined to reinstall Blixt because of a session
conflict. We checked the reported owner against our bound session and
matched the installed APK's digest to an earlier project run. With approval,
we reinstalled only the regtest package via ADB and opened it through
the device helper. No wallet was created. The held-out apps stayed closed.

### Fourth 4d CI run

The [push at `42d009c`](https://github.com/smolcars/bloody-kotlin/actions/runs/51755787801)
passed in 59 seconds. The job took 56 seconds (0.93 runner minutes),
meeting the budget and finishing eight seconds below the previous
job. The workflow and runner were unchanged. All 91 native tests ran
in about 10.6 seconds, workspace checking took 35.6 seconds and the
two Python suites passed all 44 tests.

We also measured three alternating pairs of clean local copies on
macOS, reversing order in the middle pair. Each ran the full suite for
its revision, including 16 additional native tests in this delivery.

| Step | Version | Median wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | `4dd6e2d` | 5.83 | 13.45 | 2,757 |
| Native tests | `22bc90f` | 6.59 | 14.45 | 2,680 |
| Workspace check | `4dd6e2d` | 14.92 | 37.49 | 5,002 |
| Workspace check | `22bc90f` | 14.36 | 36.54 | 4,865 |

Median combined wall time was 20.75 and 20.95 seconds respectively.
The new Unicode tables did not increase workspace check time in
these runs. The comparison includes all four library changes.

## Final 4d delivery

### Library, shared tables and runtime

From `210b6bf` through `a9e927d`, the last translated library code left
the compiler, along with the shared table entries and runtime operations
that nothing used. The [library](#remaining-library-work) and
[runtime](#remaining-storage-and-runtime-work) lists describe each step
and what was compared.

| Tracked Blood source, including tests | Fourth delivery | Final delivery | Change |
| --- | ---: | ---: | ---: |
| `compiler/go` | 3,964 | 0 | −3,964 |
| Other Blood files | 644,445 | 621,979 | −22,466 |
| All Blood files | 648,409 | 621,979 | −26,430 |

### Compiler checks on the final 4d delivery

These results are for the two release binaries built from `a9e927d`. All
93 native tests, the workspace check and 44 Python tests passed. Lint
exited 1 with 201 inherited warnings, down from 210. The CLI built in
100.06 seconds and the verifier in 115.62 seconds. Sampled peak memory
for the process trees was 7,563 and 8,325 MiB. The CLI is 31,810,730
bytes, down from 31,877,658.

The CLI matched the previous delivery on 46 command line and filesystem
cases, 205 server sessions and 1,251 extra protocol cases. The two usage
lines without `-blockprofile` are the only difference. All 14 fatal paths
passed. In the 23 packages, all 5,730 passes and 489 skips matched by
name, including subtests. Eleven filetree, 22 interoperability and four
sharding checks passed. All eight Kotlin reports matched the frozen
results in 151.91 seconds with a peak of 2,947 MiB. The
[known differences](BASELINES.md#jetbrains-test-data) remain.

### Linux and Windows checks on the final 4d delivery

On x86-64 Linux, the same commit passed all 93 native tests and the
workspace check. A release verifier with optimizer level zero matched
eleven package groups with 1,191 passes and eight inherited skips. They
include the filetree, interoperability and sharding checks.

For Windows, the CLI from `3072290` compiled to intermediate code. No
remaining foreign function needs the library we stopped linking. We did
not run the compiler on Windows.

### Server checks on the final 4d delivery

Using the [server protocol](#server-checks), we alternated 24 requests
per compiler and excluded the first three. We ran the comparison four
times. The table has the median of the four results.

| 30 files, warm medians | Wall (ms) | CPU (ms) | Peak RSS (MiB) |
| --- | ---: | ---: | ---: |
| Fourth delivery | 293.5 | 627.7 | 736.1 |
| Final delivery | 299.2 | 634.3 | 738.5 |

Peak growth after warmup was at most 3.7 MiB. Both compilers settled near
either 710 or 757 MiB in different runs. The last three runs, after the
app builds, were within 1% of each other on all three measures. We draw no
speed conclusion. The 300-file run, pipe and error checks passed and the
thread count stayed at six after syntax errors.

### Review of the final 4d delivery

Claude and Gemini reviewed the delivery in three rounds and approved
`a9e927d`. Gemini found the reader sizes and the race between workers.
We [reproduced both](#remaining-storage-and-runtime-work) before fixing
them. One finding was wrong: Claude read the removed `GODEBUG` settings
as a behavior change, but the old code never read that variable.

### Android checks on the final 4d delivery

These are single builds with unit tests. Memory is the sampled peak
of the process tree. The last column compares the complete APK sets
with the fourth delivery.

| App | Kotlin tasks | Pass | Skip | Fail | Seconds | Peak MiB | Identical APKs |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | --- |
| noah | 2 | 4,504 | 0 | 0 | 59.99 | 5,766 | yes |
| Mihon | 20 | 151 | 0 | 0 | 45.10 | 4,487 | no |
| Wikipedia | 4 | 514 | 0 | 0 | 96.22 | 5,642 | yes |
| LibreTube | 2 | 9 | 0 | 0 | 27.27 | 3,868 | yes |
| Fossify Gallery | 1 | 0 | 0 | 0 | 23.21 | 3,691 | yes |
| Blixt Wallet | 19 | 8 | 0 | 0 | 131.87 | 6,982 | no |
| Now in Android | 49 | 170 | 0 | 3 | 94.19 | 5,499 | yes |
| Tasks | 18 | 4,757 | 3 | 2 | 156.30 | 5,969 | yes |
| Element X | 371 | 5,031 | 16 | 0 | 479.76 | 9,334 | yes |

The builds produced 17 APKs from 486 fresh Kotlin tasks covering 12,054
source inputs. The audit verified each compilation against the new
binary, including generated sources and unit tests. All 207 suites
matched the reference and the previous delivery by test and assertion.
The totals were 15,144 passes, 19 skips and five baseline failures. The
three Now in Android failure images matched byte for byte. Tasks had the
other two failures. Gallery has no unit tests.

Seven APK sets were identical to the fourth delivery. In Mihon, the
build time and a hash from its resource generator changed. Both are in
the generated source files. Two builds on the same day differed only in
those two values and the checksums over them. For Blixt, all 1,714 class
files, 19 module files and 28 DEX files matched and only the resource
table differed. We built Blixt again the same day with the fourth
delivery's compiler. Its APK was identical to the new one, so our
compiler didn't cause the difference.

We installed one APK per app on Android 16. All nine opened to their
previous first screens, with the same elements on screen and empty
startup crash logs. We reinstalled only our own Blixt regtest package. No
wallet was created. The held-out apps stayed closed.

### Final 4d CI run

The [push at `69a65df`](https://github.com/smolcars/bloody-kotlin/actions/runs/51775272596)
passed in 49 seconds. The job took 46 seconds (0.77 runner minutes),
within the budget and ten seconds below the previous job. The workflow
and runner were unchanged. All 93 native tests ran in about 12.1 seconds,
workspace checking took 25.4 seconds and the two Python suites passed all
44 tests. The native tests took 1.5 seconds longer than in the previous
run, though they are faster in the local pairs below.

We also measured three alternating pairs of clean local copies on
macOS, reversing order in the middle pair. Each ran the full suite for
its revision, including two additional native tests in this delivery.

| Step | Version | Median wall (s) | CPU (s) | Peak RSS (MiB) |
| --- | --- | ---: | ---: | ---: |
| Native tests | `22bc90f` | 6.29 | 13.57 | 2,792 |
| Native tests | `a9e927d` | 4.82 | 10.35 | 1,805 |
| Workspace check | `22bc90f` | 14.46 | 36.63 | 4,788 |
| Workspace check | `a9e927d` | 12.33 | 30.38 | 4,625 |

Median combined wall time fell from 20.75 to 17.14 seconds.

### Phase 4 in total

| | Phase 3 | Phase 4 |
| --- | ---: | ---: |
| All Blood files (lines) | 846,133 | 621,979 |
| Translated library in `compiler/go` (lines) | 152,468 | 0 |
| CLI size (bytes) | 39,928,202 | 31,810,730 |

Compiler, Kotlin and app results stayed the same throughout. The code
still uses the translated memory model, shared type tables and numbered
callbacks, because Blood can't store a closure. The DEFLATE writer and
three archive types that hold a checksum differ from their type table
entries and are marked `shortcut:` in the source.
Windows has never run the compiler. [Phase 5](TODO.md#phase-5--kotlin-compatibility)
has not started.
