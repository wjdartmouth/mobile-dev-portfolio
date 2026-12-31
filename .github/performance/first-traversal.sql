-- Perfetto Trace Processor. This diagnostic includes launch, outside the timed taps.
WITH first_traversal AS (
    SELECT t.utid, s.ts, s.ts + s.dur AS finish
    FROM slice AS s
    JOIN thread_track AS tt ON s.track_id = tt.id
    JOIN thread AS t USING (utid)
    JOIN process AS p USING (upid)
    WHERE p.name = 'com.jianwang.portfolio.focustimer'
      AND p.pid = t.tid AND s.name = 'traversal' AND s.dur > 0
    ORDER BY s.ts LIMIT 1
)
SELECT state,
       ROUND(SUM(MIN(t.ts + t.dur, b.finish) - MAX(t.ts, b.ts)) / 1e6, 1) AS ms
FROM thread_state AS t JOIN first_traversal AS b USING (utid)
WHERE t.ts < b.finish AND t.ts + t.dur > b.ts
GROUP BY state;
