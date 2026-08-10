# Telecom Routing Engine Evaluation

### Time Spent
**Actual time spent:** ~45 minutes.

---

### Operations Escalation Answer

When Operations reports misrouted messages, I would first extract a problematic message sample (`from`, `to`, timestamp, actual destination) and locate its corresponding evaluation entry in the application logs.

Comparing this against the rules configuration will quickly surface two primary root causes:

1. **Overly Broad Pattern Shadowing:** A rule with a lower `id` containing a wildcard (`*` or prefix) matched earlier than a more specific, intended rule with a higher `id`.
2. **Duplicate ID Ordering:** If multiple rules share the same `id`, operational expectations regarding rule precedence may differ from the application's deterministic tie-breaking logic (definition order).

Additionally, I would check the application logs for recent rule-reload events to verify whether the in-memory rules matched the configuration file on disk at runtime, and verify if input formatting issues (such as missing leading `+` or non-E.164 formats) caused unexpected pattern evaluation failures.

---

### Assumptions Made
1. **Wildcard Matching:** The `*` character acts as a glob wildcard that matches zero or more characters (e.g., `+3312*` matches any string starting with `+3312`).
2. **Duplicate Rule IDs:** When rules share the same ID (e.g., ID `20`), Java’s stable sorting preserves their original definition order from the JSON file.
3. **Data Normalization:** Phone numbers arrive formatted as standard strings and do not undergo implicit stripping or normalization during pattern evaluation.