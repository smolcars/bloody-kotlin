#!/bin/bash
# Where the newest of the compilers spends its time and memory. Arguments: patterns of programs' names.
set +e
root=$GITHUB_WORKSPACE; cd $root
new=/work/w/kc/kc-$(git rev-parse --short=12 $(tail -1 bench/commits)); out=/work/w/results/profile; mkdir -p $out
sudo sysctl -q -w kernel.perf_event_paranoid=-1 kernel.kptr_restrict=0
sudo apt-get install -y -q linux-tools-$(uname -r) linux-tools-common > /dev/null 2>&1
args() { python3 - "$1" <<'P'
import json, re, sys
found = json.load(open("/work/w/results/workloads.json"))
print("\n".join(sum(found[next(k for k in found if re.fullmatch(sys.argv[1], k))], [])))
P
}
for w in "$@"; do
  n=$(echo "$w" | tr -dc 'a-z0-9'); mapfile -t a < <(args "$w"); cd /work/w/src
  perf record -q -e cpu-clock -F 1999 --call-graph fp -o /work/w/tmp/$n.p $new -jvm-target 17 -d /work/w/tmp/o "${a[@]}" > /dev/null 2>&1
  perf report -i /work/w/tmp/$n.p --no-children -g none --percent-limit 0.2 --stdio 2>/dev/null | grep -v '^$' > $out/$n.self.txt
  perf report -i /work/w/tmp/$n.p --children -g none --percent-limit 0.4 --stdio 2>/dev/null | grep -v '^$' > $out/$n.total.txt
  perf script -i /work/w/tmp/$n.p -F ip,sym 2> /dev/null | gzip > $out/$n.cpu.gz
  echo never | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf record -q -e page-faults -c 4 --call-graph fp -o /work/w/tmp/$n.m $new -jvm-target 17 -d /work/w/tmp/o "${a[@]}" > /dev/null 2>&1
  echo madvise | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf script -i /work/w/tmp/$n.m -F ip,sym 2> /dev/null | gzip > $out/$n.mem.gz
  cd $root
  echo "=== $w"; head -45 $out/$n.self.txt | cut -c1-160
done
exit 0
