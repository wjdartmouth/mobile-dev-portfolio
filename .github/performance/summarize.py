"""Only accept one complete run. XCTest can emit both activity and stdout lines."""
import re
import statistics
import sys
from pathlib import Path

samples = {}
for index, ms in re.findall(r"\bSAMPLE (\d+) ([0-9]+(?:\.[0-9]+)?)", Path(sys.argv[1]).read_text()):
    if index in samples and samples[index] != float(ms):
        raise ValueError(f"Duplicate sample {index}")
    samples[index] = float(ms)
if set(samples) != set("012345") or min(samples.values()) <= 0:
    raise ValueError(f"Missing or invalid samples {samples}")
kept = [round(samples[i], 2) for i in "12345"]
print(f"TIMINGS {sys.argv[1]} warmup={samples['0']:.2f} samples={kept} n=5 median_ms={statistics.median(kept)}")
