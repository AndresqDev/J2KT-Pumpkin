# Player event probe

Minimal reproducer for the v0.2 `handle-event` teardown trap.

The plugin registers a single **no-op** `PlayerJoinEvent` listener. No host
imports are made by the listener itself. When a player joins, the generated
async `handle-event` adapter runs the listener and then traps while tearing down
the borrowed `event` resource. Pumpkin reports:

```text
Wasm plugin store driver stopped ... wasm_plugin_policy="LegacySyncReentry"
Wasm event dispatch failed handler_id=0
```

After that the plugin store is dead: later commands, tasks, and events for that
plugin fail with `Wasm plugin store driver failed`.

## Build

Use the same pinned API and translator as the other Wasm examples:

```bash
# From the J2KT-Pumpkin repository root
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/event-probe/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar \
  wasm-tests/event-probe/src/main/java

./gradlew -p wasm-tests/event-probe build
```

The component is written to `wasm-tests/event-probe/build/event-probe.wasm`
(the Gradle project name is used for the artifact; copy it into the server's
`plugins/` directory).

## Run

Use the player probe from [`tools/player-probe`](../../tools/player-probe):

```bash
tools/player-probe/install.sh /path/to/Pumpkin
cargo build -p j2kt-external-bot
/path/to/Pumpkin/target/debug/j2kt-external-bot 127.0.0.1:25589 j2kt-tester
```

The server must be running the same Pumpkin `0.3.0+26.4-26.70` build with
offline mode, no encryption, and compression disabled.

## Expected (current) output

```text
[plugin] event-probe loading
[plugin] event-probe listener registered
Loaded j2kt-event-probe (1.0.0)
Wasm plugin store driver stopped ... error while executing at wasm backtrace:
    ...
    <wasm function ...>
Wasm event dispatch failed handler_id=0
```

The exact backtrace depends on the Kotlin/optimizer build. Instrumenting the
bridge shows the callback itself completes:

```text
J2KT handleEvent enter id=0
J2KT dispatch decode start id=0
J2KT dispatch decoded id=0 type=PLAYER_JOIN
J2KT dispatch before cleanup id=0
J2KT dispatch after cleanup id=0
<- trap on returning from the export
```

## What this means

- Event **reads** (`get-player-join`) and the listener body work.
- The trap happens in the **async export epilogue**, when the borrowed `event`
  resource is released.
- Registering the listener as blocking or non-blocking does not help.
- This is not specific to `PlayerJoinEvent`: every dispatcher that passes
  `borrow<event>` uses the same path.

The likely fix is in the Kotlin async-lift/wit-bindgen layer: borrow the event
handle without emitting an owning resource drop at task return, or change the
export ABI so `handle-event` receives the event by value only for the duration
of the call. Until then, plugins can load, register, run commands and tasks, but
must not register event listeners on Pumpkin 0.3.0 with the Kotlin/Wasm
bindings.
