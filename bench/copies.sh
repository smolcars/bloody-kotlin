#!/bin/bash
# Which functions copy how much with memcpy. Arguments: compiler and its arguments.
set +e
read -r lib off < <(python3 - <<'P'
import ctypes
at = ctypes.cast(ctypes.CDLL(None).memcpy, ctypes.c_void_p).value
for l in open("/proc/self/maps"):
    r, _, o, _, _, *p = l.split()
    a, b = (int(x, 16) for x in r.split("-"))
    if a <= at < b: print(p[0], hex(at - a + int(o, 16)))
P
)
t=/sys/kernel/tracing; [ -e $t/uprobe_events ] || sudo mount -t tracefs nodev $t
echo "memcpy at $lib $off"
sudo bash -c "echo 'p:mc $lib:$off size=%x2:u64 ra=%x30:u64' > $t/uprobe_events && echo 'hist:keys=ra.hex,size:sort=hitcount.descending:size=65536' > $t/events/uprobes/mc/trigger && echo 1 > $t/events/uprobes/mc/enable"
setarch -R "$@" > /dev/null 2>&1; echo "exit $?"
sudo cat $t/events/uprobes/mc/hist > /work/w/tmp/hist.txt
sudo bash -c "echo 0 > $t/events/uprobes/mc/enable; echo '!hist:keys=ra.hex,size:sort=hitcount.descending:size=65536' > $t/events/uprobes/mc/trigger; echo > $t/uprobe_events"
tail -5 /work/w/tmp/hist.txt
python3 - "$1" <<'P'
import bisect, collections, re, subprocess, sys
sys.path.insert(0, "bench")
def short(name):
    name = re.sub(r"^blood\$(compiler_)?", "", name)
    return re.sub(r"_[0-9a-f]{12,}\w*$", "", re.sub(r"\$[0-9a-f]+$", "", name))
syms = sorted((int(a, 16), n) for a, k, n in (l.split() for l in subprocess.check_output(["nm", sys.argv[1]], text=True).splitlines() if len(l.split()) == 3) if k in "tT")
base = 0xaaaaaaaa0000  # Of position-independent programs on arm64 without randomization
at = [a for a, _ in syms]
count, size = collections.Counter(), collections.Counter()
sizes, big = collections.defaultdict(collections.Counter), 0
for l in open("/work/w/tmp/hist.txt"):
    m = re.search(r"ra:\s*([0-9a-f]+), size:\s*(\d+) } hitcount:\s*(\d+)", l)
    if not m: continue
    ra, s, n = int(m[1], 16), int(m[2]), int(m[3])
    i = bisect.bisect(at, ra - base) - 1
    f = short(syms[i][1]) if 0 <= i and ra > base and ra - base < at[-1] + 10**6 else hex(ra)
    count[f] += n; size[f] += n * s; sizes[f][s] += n
print(f"{sum(count.values()):,} copies, {sum(size.values()) / 2**20:,.0f} MiB")
allsizes = collections.Counter()
for c in sizes.values(): allsizes.update(c)
print("by size, bytes x times:", ", ".join(f"{s} x {n:,}" for s, n in sorted(allsizes.items(), key=lambda x: -x[0] * x[1])[:25]))
for f, b in size.most_common(45):
    print(f"{b / 2**20:8.1f} MiB {count[f]:10,}  {f}  " + ", ".join(f"{s}x{n}" for s, n in sizes[f].most_common(4)))
P
