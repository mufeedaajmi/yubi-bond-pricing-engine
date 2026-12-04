# Benchmark protocol

No performance result is pre-populated because results must come from the actual target machine.

1. Record `java -version`, `mvn -version`, OS and CPU model.
2. Run `mvn clean test` once to compile and warm the JVM.
3. Use a load tool such as `hey` or Apache JMeter against `POST /api/v1/bonds/price` with the sample JSON in README.
4. Record request count, concurrency, warm-up requests, p50/p95/p99 latency, throughput, error rate and memory.
5. Repeat at least three times and report the median run.
6. Save raw output in this folder and summarize it in `SUBMISSION.md`.

Do not claim a benchmark unless you ran it and retained the command and output.
