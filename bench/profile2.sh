#!/bin/bash
set +e
root=$GITHUB_WORKSPACE; cd $root
new=$(ls /work/w/kc/kc-$(git rev-parse --short=12 d77d43722)); out=/work/w/results/callers; mkdir -p $out
sudo sysctl -q -w kernel.perf_event_paranoid=-1 kernel.kptr_restrict=0
sudo apt-get install -y -q linux-tools-$(uname -r) linux-tools-common > /dev/null 2>&1
names='syntax.Inspect syntax.node check.SystemPtr.clone_ check.SystemPtr.fresh rt_arena.moved_bytes rt_arena.Table.lookup check.CheckerPtr.extCalleesFor cmap.Shared.Load classpath.Path.may_have std.rt.buf_free_bytes check.CheckerPtr.is_below_class classfile.with_major'
args() { python3 - "$1" <<'P'
import json, re, sys
found = json.load(open("/work/w/results/workloads.json"))
print("\n".join(sum(found[next(k for k in found if re.fullmatch(sys.argv[1], k))], [])))
P
}
one() { # name, arguments
  n=$1; shift
  cd /work/w/src
  perf record -q -e cpu-clock -F 1999 --call-graph fp -o /work/w/tmp/p $new -jvm-target 17 -d /work/w/tmp/o "$@" > /dev/null 2>&1
  perf script -i /work/w/tmp/p -F ip,sym 2> /dev/null | python3 $root/bench/callers.py $names > $out/$n.cpu
  echo never | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf record -q -e page-faults -c 4 --call-graph fp -o /work/w/tmp/p $new -jvm-target 17 -d /work/w/tmp/o "$@" > /dev/null 2>&1
  echo madvise | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf script -i /work/w/tmp/p -F ip,sym 2> /dev/null | python3 $root/bench/callers.py $names > $out/$n.mem
  rm -f /work/w/tmp/p; cd $root
  echo "=== $n"; paste <(head -40 $out/$n.cpu | cut -c1-80 | expand | awk '{printf "%-82s\n", $0}') <(head -40 $out/$n.mem | cut -c1-80)
}
for w in 'generic 100' 'large 251' 'java \d+' statements; do mapfile -t a < <(args "$w"); one "$(echo "$w" | tr -dc 'a-z0-9')" "${a[@]}"; done
for f in /work/w/src/shape/*_*.kt; do one $(basename $f .kt) -cp $KOTLIN_HOME/lib/kotlin-stdlib.jar shape/$(basename $f); done
for w in 'generic 25' 'large 31'; do
  mapfile -t a < <(args "$w"); echo "=== copies: $w"; cd /work/w/src
  (cd $root; cat bench/copies.sh) > /work/w/tmp/copies.sh; mkdir -p bench; bash /work/w/tmp/copies.sh $new -jvm-target 17 -d /work/w/tmp/o -j 1 "${a[@]}" 2>&1 | tee $out/copies-$(echo "$w" | tr -dc 'a-z0-9').txt | cut -c1-200
  cd $root
done
exit 0
