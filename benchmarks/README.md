# Benchmarks

JMH benchmarks that read the same RSS-like feed with a hand-written `XmlPullParser` loop, with xPull, and with the parser alone.
A standalone project: it compiles the library sources next to the benchmark, so nothing needs to be installed first.

```bash
cd benchmarks
../mvnw -B -ntp package dependency:build-classpath -Dmdep.outputFile=target/cp.txt
java -cp "target/classes:$(cat target/cp.txt)" org.openjdk.jmh.Main FeedBenchmark
```

Numbers depend on the machine, the JDK and the parser; run it on yours before deciding anything. CI only checks that it compiles.
