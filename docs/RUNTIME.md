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
program's variables and the heap.

The compiler only allocates and never collects. Each thread takes
memory from its own chunk, and the process returns everything on exit.

## Threads and locks

[Threads](../rt/thread.blood) and [locks](../rt/lock.blood) are our own,
not those of Blood's library. A lock is a word inside a record of the heap,
which other threads reach through a handle, while a `Mutex` of the library
belongs to one owner that lends it. A thread needs its own chunk of the heap
and a large stack, because the compiler recurses as deep as its input is
nested. The runtime also counts the threads that aren't waiting, so that the
output is written before all of them wait.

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

Blood 0.0.26 can pass a closure on but not store one. Replace a callback in a
struct by an enum with a case for each, as `Lvalue` in
[codegen](../compiler/codegen/lvalue.blood) does. What a
thread does is a value of [Work](../compiler/parallel/work.blood).

`blood check` accepts a closure that directly calls the function it is written
in, but `blood build` can refuse it with `bad_callback`. Put a small function in
between, as [`approx_arguments`](../compiler/check/anon.blood) is. So build after a
change to closures. `blood check` alone doesn't prove that they compile.

## Server mode

With `-serve` the compiler reads one JSON array of arguments per line and
answers each with a JSON object. It keeps the libraries it has read. Nothing
is freed, so once its heap is twice as large as after it last read a class path,
but at least 256 and at most 512 MiB, the server sets `exit` in the answer and
ends, as it does after a failure that isn't a diagnostic. The client then
starts another for its next compile, and must not send a request before it has
the answer to the one before. The [source](../compiler/cmd/kc/serve.blood)
describes the protocol.

A single compile can take far more than that. The Gradle hook starts a new
process for each compile; conformance checks reuse `-serve`.

The server has no timeout for a stuck worker. That is up to the client.

## Server checks

Set up the [verification environment](INDEPENDENCE.md#verification) and
run this on macOS or Linux from the repository root.

```sh
proof check-server
```

It sends 24 compiles of a generated 31-file program to a server, runs
each result on the JVM and fails if a server takes more than 512 MiB.
It also covers a 301-file program, changing class paths, diagnostics,
syntax errors and hundreds of small compiles. `proof check-files` covers
a broken request.

```sh
proof check-files
```

This compiles missing, unreadable and odd files, and writes to broken pipes
and full disks. On Linux it compares messages, exit codes and outputs with
[tests/files.tsv](../tests/files.tsv), which `--print` makes. `--base` compares
with an older executable instead, also on macOS.

```sh
proof check-options
```

This checks what the options do, with the messages and exit codes in
[tests/options.tsv](../tests/options.tsv), and what the compiler still finds in
programs with syntax errors. `--compiler` checks another executable.

```sh
proof check-repeats
```

The compiler generates a program's files at the same time. This compiles
programs in which one file copies the inline functions of the other 10 times
each, and fails if the classes aren't always the same. `--compiler` checks
another executable. `proof` has the [tools in Blood](INDEPENDENCE.md#tools-in-blood).

A server has to give the same as a process that compiles one program: the same
class files, messages and exit code, whatever it compiled before. CI repeats
some of the programs of every suite for that. This repeats all of them:

```sh
proof record-outputs --repeat 1 FOLDER cases programs generated box diagnostics
```

A program that the suite compiles in a server is also compiled alone, and then
a second time in the server. One that it compiles alone is also compiled twice in a new
server. With `--repeat 4` it's one in four, others in each run. If something
differs, the output names the program and the file, and the suite fails.

To compare the speed of two versions, keep the older executable outside the
checkout and pass it to `proof check-server` with `--baseline`. The order
alternates, and the median times leave out three warm-up requests.
