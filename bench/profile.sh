#!/bin/bash
# What the sampling tools can say on this machine. Tried for the first time, so nothing here may fail the job.
set +e
cd /work/w/src || exit 0
new=$(ls /work/w/kc/kc-$(cd "$GITHUB_WORKSPACE" && git rev-parse --short=12 d77d43722))
out=/work/w/results/profile; mkdir -p $out
sudo sysctl -w kernel.perf_event_paranoid=-1 kernel.kptr_restrict=0
sudo apt-get install -y -q linux-tools-$(uname -r) linux-tools-common > $out/apt.log 2>&1; tail -2 $out/apt.log
which perf; perf --version
args() { python3 - "$1" <<'P'
import json, re, sys
found = json.load(open("/work/w/results/workloads.json"))
name = next(k for k in found if re.fullmatch(sys.argv[1], k))
print("\n".join(sum(found[name], [])))
P
}
export BLOOD_CACHE_DIR=/work/w/cache/blood
cd "$GITHUB_WORKSPACE"
blood profile --help
i=0
for w in 'generic 100' 'large 1001' 'java \d+' 'statements' 'small'; do
  i=$((i + 1)); n=$(echo "$w" | tr -dc 'a-z0-9')
  mapfile -t a < <(args "$w")
  cd /work/w/src
  perf record -q -e cpu-clock -F 1999 --call-graph fp -o /work/w/tmp/$n.cpu $new -jvm-target 17 -d /work/w/tmp/out-$n "${a[@]}" > /dev/null 2> $out/$n.rec
  perf report -i /work/w/tmp/$n.cpu --no-children -g none --percent-limit 0.3 --stdio 2>/dev/null | grep -v '^$' > $out/$n.self.txt
  perf report -i /work/w/tmp/$n.cpu --children -g none --percent-limit 0.5 --stdio 2>/dev/null | grep -v '^$' > $out/$n.total.txt
  # Nothing is freed, so where pages are first touched is where the memory goes.
  echo never | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf record -q -e page-faults -c 1 --call-graph fp -o /work/w/tmp/$n.mem $new -jvm-target 17 -d /work/w/tmp/out-$n "${a[@]}" > /dev/null 2>> $out/$n.rec
  echo madvise | sudo tee /sys/kernel/mm/transparent_hugepage/enabled > /dev/null
  perf report -i /work/w/tmp/$n.mem --no-children -g none --percent-limit 0.3 --stdio 2>/dev/null | grep -v '^$' > $out/$n.memself.txt
  perf report -i /work/w/tmp/$n.mem --children -g none --percent-limit 0.5 --stdio 2>/dev/null | grep -v '^$' > $out/$n.memtotal.txt
  echo "=== $w"; head -30 $out/$n.self.txt; echo; head -30 $out/$n.memself.txt
  timeout 120 blood profile --bin $new --sample --limit 40 -- -jvm-target 17 -d /work/w/tmp/out-$n "${a[@]}" > $out/$n.blood-sample.txt 2>&1; tail -5 $out/$n.blood-sample.txt
  timeout 200 blood profile --bin $new --alloc --limit 40 -- -jvm-target 17 -d /work/w/tmp/out-$n "${a[@]}" > $out/$n.blood-alloc.txt 2>&1; tail -5 $out/$n.blood-alloc.txt
  cd "$GITHUB_WORKSPACE"
done
exit 0
