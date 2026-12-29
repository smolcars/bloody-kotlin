#!/bin/bash
# The compilers of all commits, made ready to run
mkdir -p /work/w/kc
for c in $(cat bench/commits); do python3 tools/ci_store.py get "bench-bin-$(git rev-parse --short=12 $c)" /work/w/kc || exit 1; done
chmod +x /work/w/kc/*; ls -l /work/w/kc; lscpu | head -20; free -m
