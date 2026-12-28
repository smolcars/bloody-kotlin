#!/bin/bash
# Replaces the copies of Go's Printf and string builders. Run it in the root of a clean checkout.
set -e
S=$(cd "$(dirname "$0")" && pwd)
python3 "$S/messages.py"            # the compiler; prints the calls that it leaves
python3 "$S/hand.py" "$S/messages_hand.py"       # what no rule covers; prints NOT FOUND or TWICE if a place has changed
python3 "$S/messages.py" tests
python3 "$S/hand.py" "$S/messages_tests_hand.py"
python3 "$S/writers.py"
python3 "$S/hand.py" "$S/writers_hand.py"
python3 "$S/arity.py"               # calls whose number of arguments doesn't fit
git diff --check
