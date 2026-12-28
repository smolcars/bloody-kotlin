"""Reads `perf script -F ip,sym` and says which of our functions the samples belong to: the innermost
one that isn't of the runtime, std or libc. Arguments: how many samples stand for one, names whose callers to show."""
import collections, re, sys

BELOW = re.compile(r"^(rt_|std\.|qfnthunk|memcpy|memmove|memset|\[|$|__|el0|_raw|do_|pthread|clear_page|0x)")


def short(name):
    name = re.sub(r"^blood\$(compiler_)?", "", name)
    return re.sub(r"_[0-9a-f]{12,}\w*$", "", re.sub(r"\$[0-9a-f]+$", "", name))


def stacks():
    stack = []
    for line in sys.stdin:
        line = line.strip()
        if not line:
            if stack:
                yield stack
            stack = []
        elif re.match(r"^[0-9a-f]+ ", line):
            stack.append(short(line.split(" ", 1)[1].split("+0x")[0]))
    if stack:
        yield stack


names = sys.argv[1:]
owners, total, inside = collections.Counter(), 0, {n: collections.Counter() for n in names}
for stack in stacks():
    total += 1
    ours = [f for f in stack if not BELOW.match(f)]
    owners[ours[0] if ours else "-- " + stack[0]] += 1
    for name in names:
        # The first frame outside of the function and its own helpers
        at = next((i for i, f in enumerate(stack) if f == name), None)
        if at is not None:
            rest = [f for f in stack[at:] if f != name and not BELOW.match(f) and f not in ("syntax.inspect_each", "syntax.Part.enter")]
            inside[name][" < ".join(rest[:3]) if rest else "-"] += 1
print("samples", total)
for f, n in owners.most_common(60):
    print(f"{100 * n / total:6.2f}%  {f}")
for name in names:
    whole = sum(inside[name].values())
    print(f"\n{name}: {100 * whole / max(total, 1):.2f}%, called by")
    for f, n in inside[name].most_common(14):
        print(f"{100 * n / total:6.2f}%  {f}")
