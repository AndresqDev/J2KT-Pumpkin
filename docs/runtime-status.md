# Runtime status (experimental)

This branch updates the Java-to-Kotlin stack to Pumpkin's v0.2 WIT and Pumpkin
0.3.0. Build, translation, componentization, commands, tasks and the full plugin
lifecycle are green on x86_64. Player **event dispatch** is blocked by an ABI
teardown bug in the generated async `handle-event` export, isolated with the
minimal probe in [`wasm-tests/event-probe`](../wasm-tests/event-probe).

## Verified

- `pumpkin-api` 0.2.0 compiles and publishes to Maven Local with Kotlin 2.5.0.
- `pumpkin-stub` 0.3.0 builds; it contains 285 event variants and the v0.2 event
  record fields.
- J2KT translates the five use-case examples and five packet examples with zero
  translation errors.
- Both Wasm projects compile and assemble components; `wasm-tools validate`
  passes. The generated component imports `pumpkin:plugin@0.2.0` and no WASI
  Preview 1/2 interfaces.
- On Pumpkin `0.3.0+26.4-26.70` x86_64, the full `j2kt-core-use-case` component
  loads, registers permissions, runs `onLoad`, logs heap/world state, schedules
  delayed/repeating tasks, executes `/j2ktcore`, and unloads.
- Cold component load takes about 124 seconds on the test host; with the
  Pumpkin component cache present, startup takes about 182 ms.
- Console command output: `core command executed by Server`.
- Plugin logs include `core use case loading in data`, world state, and
  `delayed task on ... tps`.
- A command-only probe ([`wasm-tests/command-probe`](../wasm-tests/command-probe))
  validates the **player** command path end to end with the external client: the
  plugin logs `command-probe invoked by j2kt-tester`, the client receives
  `probe command ok for j2kt-tester`, and the store stays alive.
- The player join handler **body** runs: the server applies the new join message
  (`Welcome j2kt-tester`) and the player receives `Use /j2ktcore to test the
  plugin`. The process then traps while returning from the event export; see the
  blocker below.

## Player event ABI blocker

Registering even a no-op `PlayerJoinEvent` listener kills the plugin store on
the first player join:

```text
Wasm plugin store driver stopped
  error=error while executing at wasm backtrace:
    ...
  wasm_plugin_policy="LegacySyncReentry"
Wasm event dispatch failed handler_id=0
```

Instrumentation of the bridge shows that the handler completes normally:

```text
J2KT adapter handle-event p0=0 p1=2 p2=3
J2KT adapter resources built eventHandle=3
J2KT handleEvent enter id=0
J2KT dispatch decode start id=0
J2KT dispatch decoded id=0 type=PLAYER_JOIN
J2KT dispatch before cleanup id=0
J2KT dispatch after cleanup id=0
<- trap on returning from the export
```

Findings:

- `event.get-player-join()` works; the decoded type is `PLAYER_JOIN`, and the
  child handles are valid (`event=3 player=4 msg=5`).
- Both blocking and non-blocking listeners trap; blocking traps inside/after
  `set-player-join`, non-blocking traps after `cleanup()`.
- Leaking the child resources and zeroing the wrapper handle do not help.
- Forcing a real async suspension inside the handler
  (`server.getAllEnchantmentIds()` succeeds) does not help.
- Zeroing the event handle in the bridge and at the end of `dispatch` does not
  help.
- Bypassing `AsyncSupport.startTask` with a direct synchronous adapter removes
  the original epilogue trap but introduces an earlier cast failure in the
  generated export wrapper, so it is not a workaround.
- The same failure occurs with a listener that performs no host imports, so the
  listener logic is not involved.
- Commands (`handle-command`) and scheduled tasks (`handle-task`) use the same
  async export machinery and work. The only difference is `handle-event` takes
  `event: borrow<event>`.
- Kotlin 2.5.0 is the latest published compiler. The generator branch tip is
  still `Snowiiii/wit-bindgen@40c47bf`; Pumpkin `master` still passes
  `Resource::new_borrow(owned.rep())` and drops the owned event after the call.

This points at the borrow resource teardown in the Kotlin async-lift path (the
`wit-bindgen` Kotlin PR plus Kotlin 2.5.0), not at the plugin or the compat
layer. A fix must either avoid an owning drop for the borrowed event at task
return or change the event export ABI. The reproducer and expected output are in
[`wasm-tests/event-probe/README.md`](../wasm-tests/event-probe/README.md).

## Permission naming finding

Plugin command permissions must use a namespaced node:

```java
new Permission("j2kt-command-probe:use", ...)
commands.register(context, command, "j2kt-command-probe:use", ...)
```

Without the `:`, Pumpkin registers the node as written but the command
requirement builds `plugin-name:plugin-name.node`, so players are denied while
the console (Server sender) still succeeds. The `uc1` examples already use
`j2kt-core-use-case:core.use` and are unaffected.

## Fixes found during runtime bring-up

1. The original `AsyncSupport.blockOn` cleared the active component task context
   and is not safe for host imports from an async export. The generated bindings
   now use `AsyncSupport.blockOnCurrent`, which drives the active task's
   waitable set.
2. Synchronous imports used `withScopedMemoryAllocator`. Host-owned return values
   (strings/lists) free `cabi_realloc` memory inside the adapter, and nesting
   that allocator under an async export task hangs Pumpkin/Wasmtime. The
   generated sync adapters now use `HeapMemoryAllocator` with a `finally`
   cleanup.
3. The synchronous import ABI was initially lowered with the host's sync path;
   host imports declared `async` in WIT use the async canonical ABI and block
   through `blockOnCurrent`. This is required for Pumpkin 0.3.0.

The generator changes are applied to the pinned Kotlin/wit-bindgen PR and
captured in [`pumpkin-api/tools/wit-bindgen-j2kt.patch`](../pumpkin-api/tools/wit-bindgen-j2kt.patch).

## Probes

The following isolated probes load on Pumpkin 0.3.0 x86_64:

- empty `onLoad`;
- only an async import (`context.reloadCommandsForEveryone()`);
- only a synchronous `Logging.log`;
- `"..." + context.getDataFolder()` returning `data`;
- `PumpkinCompatPlugin` with an empty `onLoad`;
- `PumpkinCompatPlugin` with metadata permissions (auto-approved);
- command-only plugin with a real player and a namespaced permission.

The full uc1 component was initially reported as blocked because the first
checks used timeouts shorter than the cold JIT load time. With a long enough
startup window it runs correctly.

## Pending

- Fix the borrowed-event teardown in the Kotlin async-lift/wit-bindgen path,
  then re-run the uc1 player join/chat/leave/death validations.
- ARM64 host: Pumpkin's ARM64 binary fails to load the full 1.2 MB component
  with `unable to make memory executable` after 204 s, while the identical
  component loads on x86_64 and `wasmtime compile` succeeds on ARM64. A longer
  15-minute run reproduced the same failure at the same point, so it is not a
  JIT timeout. This is a host/Wasmtime environment issue; use an x86_64 Pumpkin
  host for runtime validation.
- Complete the runtime mirror of the remaining WIT functions and the native
  WASI preview1 → preview3 bridge.

## Commands used

```bash
# Build/publish the vendored API
./gradlew -p pumpkin-api :api:publishToMavenLocal :gradle-plugin:publishToMavenLocal

# Translate and build the use-case component
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/uc1/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar examples/wasm/use-cases/uc1
./gradlew -p wasm-tests/uc1 build

# Build the event reproducer
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/event-probe/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar wasm-tests/event-probe/src/main/java
./gradlew -p wasm-tests/event-probe build

# Run with a warm component cache
mkdir -p cache
./pumpkin

# Player probe (Rust, uses Pumpkin's own protocol crate)
tools/player-probe/install.sh /path/to/Pumpkin
cargo build -p j2kt-external-bot
./target/debug/j2kt-external-bot 127.0.0.1:25589 j2kt-tester [command]
```
