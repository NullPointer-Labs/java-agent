# java-agent

Fixing an N+1 query in a running Spring Boot API without a restart, a redeploy or a changed source file,
by attaching a Java agent to the live process with `java.lang.instrument`.

Companion code for the Null Pointer video **Hacking the JVM | From 101 queries to 1** (https://youtu.be/0_n8E7guwHk).

## The problem

`GET /orders` loads 100 orders and then touches each order's lazy `items` collection.
Hibernate goes back to the database once per order:

| | Queries per request | Latency (local DB) |
|---|---|---|
| Before | 101 (1 for orders + 100 for items) | ~196 ms |
| After the live hotfix | 1 (`LEFT JOIN FETCH`) | ~11 ms |

With 2 ms of network per query in production, the 101 round trips alone cost ~200 ms, and the number grows with every new order.
Nothing in the application log points to it. `pg_stat_statements` is the judge: it counts every query on the database side.

## Modules

| Module | What it is |
|---|---|
| `layers-tour` | Small program that prints the class file magic and the class loader chain |
| `orders-api` | Spring Boot 4 + JPA + Postgres 18 API with an N+1 endpoint (`GET /orders`) |
| `agent` | The Java agent: `premain`, `agentmain`, ASM and Byte Buddy transformers |
| `attach` | Launcher that attaches the agent to a running JVM by PID (Attach API) |

## Tags

Each tag is a working state of the project, in the order of the video.

| Tag | What it adds |
|---|---|
| `layers-tour` | Class file magic (`CAFEBABE`), class file version and the `app -> platform -> bootstrap` loader chain |
| `orders-api` | The API and its N+1 endpoint: 101 queries per request |
| `hello-agent` | Minimal agent with `premain` and a `ClassFileTransformer` that logs every loaded class |
| `raw-transformer` | Dumps the bytes of a target class and patches a string literal with ASM |
| `jdbc-query-counter` | Byte Buddy advice on the Postgres driver: queries and time per HTTP request |
| `attach-live` | `agentmain` plus the attach launcher: the counter is loaded into a process that is already running |
| `live-hotfix` | `retransformClasses` swaps the slow repository call in `OrderService`: 101 queries become 1 |
| `agent-hardening` | Script that runs the API with dynamic agent loading or the attach mechanism disabled |

```bash
git checkout live-hotfix
```

## Requirements

- JDK 25 on the `PATH` (`java`, `javap` and `jcmd`); Gradle uses it as the toolchain
- Docker (Postgres 18 with `pg_stat_statements`)

## Run

Database and builds:

```bash
docker compose up -d db
./gradlew :orders-api:bootJar :agent:jar :attach:installDist
```

Agent loaded at startup (`-javaagent` runs `premain` before `main`):

```bash
java -javaagent:agent/build/libs/agent.jar=mode=queries -jar orders-api/build/libs/orders-api.jar
curl localhost:8080/orders
```

Agent attached to a running process (Attach API, `agentmain`):

```bash
java -jar orders-api/build/libs/orders-api.jar
jcmd                                   # find the PID of orders-api.jar
attach/build/install/attach/bin/attach <pid> agent/build/libs/agent.jar mode=queries
curl localhost:8080/orders             # 101 queries
attach/build/install/attach/bin/attach <pid> agent/build/libs/agent.jar mode=hotfix,dump=build/dump
curl localhost:8080/orders             # 1 query, same PID
```

Count the queries on the database side:

```bash
docker compose exec db psql -U orders -c "select pg_stat_statements_reset();"
curl -s localhost:8080/orders > /dev/null
docker compose exec db psql -U orders -c "select calls, query from pg_stat_statements where query ilike '%order%' order by calls desc;"
```

Hardened run (attaching is refused):

```bash
scripts/run-hardened.sh no-dynamic-agents   # -XX:-EnableDynamicAgentLoading
scripts/run-hardened.sh no-attach           # -XX:+DisableAttachMechanism
```

## Agent arguments

Comma-separated `key=value` pairs after `agent.jar=` (or as the last argument of `attach`).

| Argument | Meaning |
|---|---|
| `mode=queries` | Count SQL executions and time per HTTP request |
| `mode=hotfix` | Retransform `OrderService` to call `findRecentWithItems` (attach only) |
| `target=<internal/ClassName>` | Class to dump or patch (`raw-transformer`) |
| `dump=<dir>` | Where class bytes are written (default `dump`) |
| `patchMethod`, `patchOld`, `patchNew` | Method and string literal to swap (`raw-transformer`) |

## Limits

- `retransformClasses` can change method bodies only: no new fields, methods or changes to the class hierarchy (JVM TI).
- Since JDK 21 (JEP 451), loading an agent into a running JVM prints a warning; a future JDK will refuse it unless the JVM starts with `-XX:+EnableDynamicAgentLoading`.
- The hotfix lives only in memory: it is gone on the next restart. It buys time. The real fix is deploying the code that uses `JOIN FETCH`.

## References

- [`java.lang.instrument`](https://docs.oracle.com/en/java/javase/25/docs/api/java.instrument/java/lang/instrument/package-summary.html)
- [JVM Specification, chapter 4: the class file format](https://docs.oracle.com/javase/specs/jvms/se25/html/jvms-4.html)
- [JEP 451: Prepare to Disallow the Dynamic Loading of Agents](https://openjdk.org/jeps/451)
- [ASM](https://asm.ow2.io) and [Byte Buddy](https://bytebuddy.net)
