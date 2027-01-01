#!/usr/bin/env bash
# Run the same offline checks locally and in a clean Actions checkout.
set -euo pipefail
cd "$(dirname "$0")/.."
echo "Release checks at $(git rev-parse HEAD)"
ignored=$(git ls-files --cached --ignored --exclude-per-directory=.gitignore)
if [[ -n "$ignored" ]]; then
    printf 'Tracked files covered by repository ignore rules:\n%s\n' "$ignored" >&2
    exit 1
fi

# The migration fixtures and capture tests use Python assertions.
unset PYTHONOPTIMIZE
python3 -m unittest discover -b -s scripts -p 'test_*.py'
python3 -m unittest discover -b -s scripts/demos -p test_capture.py
python3 scripts/verify-portfolio.py
python3 scripts/check-room-upgrades.py
