# Runtime and server

How the [runtime](../rt) manages memory, and what to check after changing
it. Comments in the source have the details. The runtime started as the
one from [bloody-tsc](https://github.com/smolcars/bloody-tsc/blob/c59089960f0240dcc98a32bc10d7ecee98e83ffc/docs/DESIGN.md).

## Heap

The [heap](../rt/heap.blood) reserves 32 GiB of addresses. A pointer is a
32-bit handle that counts units of eight bytes. The top 2^24 handles index
a table of addresses that don't fall on such a unit, for example inside a
string. The table never drops an entry, and the runtime stops if it fills up.
[String literals](../rt/literal.blood) are copied once, to a range between the
program's variables and the heap that is never freed and never scanned.

A normal compile only allocates and never collects. Each thread takes
memory from its own chunk, and the process returns everything on exit.

## Collection

Server mode and a few tests open a traced scope with `gc_begin`. New
objects then go to a separate range that the [collector](../rt/gc.blood)
can sweep. Objects never move. Keep these rules when changing code that
runs inside a scope.

- Only one goroutine collects, while all other workers are idle or at a
  known safe wait. Workers must finish their output before they join the
  idle list.
- A value that must survive a collection needs a root. Temporary roots
  form a list. `gc_mark` saves its head and `gc_drop` restores it.
- Collection stops the process if a calling function holds references
  without roots.
- Typed objects carry a layout, so their numeric fields can't keep other
  objects alive. Untyped storage is scanned for anything that looks like
  a handle. Put raw data such as filters in a byte slice, and large numbers
  such as file times that outlive a compile in text.
- The collector also reads the unused bytes between two fields, and Blood may
  leave anything there. In whatever outlives a compile, give them a field of
  their own that is zero. `tools/test_layouts.py` checks this for typed records
  and values made once. It doesn't see other values made with `rt.Ptr.new`,
  such as the variables of a closure, or the elements of slices and maps. About
  60 kinds of those still have such bytes. From reading the code, each belongs
  to a single compile or to a tool.
- Objects boxed under a type tag must match the size and fields in the
  [shared type table](../compiler/gen/data.blood).
- After a recovered panic, a helper thread in a scope releases its memory
  and exits. Outside a scope it waits until the process ends.

A scope holds up to 9 GiB of objects and one object up to 1 GiB. A compile
that needs more fails.

After changing the layout, run the
[library](../compiler/check/retained_test_.blood) and
[weak reference](../compiler/interop/retention_test_.blood) tests.
They have caught false references that the other tests missed.

## Services and build time

Don't `provide` a service inside a circle of calls that goes through most of
the compiler. The class path asks the Java reader for a class, which asks the
class path for others. While a service answered the reader, Blood's borrow check
took 71 s instead of 3 s on every build. Pass the callback's object as a value
and call plain functions, as `Outside` in
[javasrc](../compiler/javasrc/sources.blood) does. A service is fine if
nothing that it calls leads back to the `provide`. To see the check's time,
run `blood build --self-profile` and read the line `access`.

## Closures

Blood 0.0.25 can pass a closure on but not store one. Replace a callback in a
struct by an enum with a case for each, as `Lvalue` in
[codegen](../compiler/codegen/lvalue.blood) does. Some structs still hold an
`rt.Func`, a number that a table turns into a function.

`blood check` accepts a closure that directly calls the function it is written
in, but `blood build` can refuse it with `bad_callback`. Put a small function in
between, as [`approxArgs`](../compiler/check/anon.blood) is. So build after a
change to closures. `blood check` alone doesn't prove that they compile.

## Server mode

With `-serve` the compiler reads one JSON array of arguments per line and
answers each with a JSON object. It keeps the libraries it has read and
collects once traced allocations grow past its headroom, after a recovered
panic, or on a blank line. The [source](../compiler/cmd/kc/serve.blood)
describes the protocol.

Memory stays level across requests, but can stay at the size of the
largest one. Collecting also takes time. In our
[measurements](../README.md#speed-and-memory) a new process was faster and
used less memory on multi-file builds. The Gradle hook starts a new process
for each compile; conformance checks reuse `-serve`.

The server has no timeout for a stuck worker. That is up to the client.

## Server checks

Set up the [verification environment](INDEPENDENCE.md#verification) and
run this on macOS or Linux from the repository root.

```sh
python3 tools/check_server.py
```

It sends 24 compiles of a generated 31-file program to one process, runs
each result on the JVM and fails if memory keeps growing after the warm-up.
It also covers a 301-file program, changing class paths, diagnostics,
broken input and the number of threads after syntax errors.

```sh
python3 tools/check_files.py
```

This compiles missing, unreadable and odd files, and writes to broken pipes
and full disks. On Linux it compares messages, exit codes and outputs with
[tests/files.tsv](../tests/files.tsv), which `--print` makes. `--base` compares
with an older executable instead, also on macOS.

To compare the speed of two versions, keep the older executable outside the
checkout and pass it to `check_server.py` with `--baseline`. The order
alternates, and the medians leave out three warm-up requests.
