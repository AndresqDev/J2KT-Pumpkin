# Runtime status (experimental)

This branch updates the Java-to-Kotlin stack to Pumpkin's v0.2 WIT and Pumpkin
0.3.0. The build, translation, componentization, command/task runtime, and
static validation are green. Player-event simulation remains to be automated
with a protocol-778 bot.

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
- `PumpkinCompatPlugin` with metadata permissions (auto-approved).

The full uc1 component was initially reported as blocked because the first
checks used timeouts shorter than the cold JIT load time. With a long enough
startup window it runs correctly.

## Pending

- Player-event runtime simulation. `mineflayer` 1.68 / `minecraft-protocol` 1.68
  do not support Pumpkin's protocol 778. The next option is Pumpkin's own
  headless client bot (`tools/pumpkin-headless-client-bot`), adapted to connect
  to an external server.
- ARM64 host: Pumpkin's ARM64 binary fails to load even the minimal component
  with `unable to make memory executable`, while the identical component loads
  on x86_64 and `wasmtime compile` succeeds on ARM64. This is a host/Wasmtime
  environment issue; use an x86_64 Pumpkin host for runtime validation.

## Commands used

```bash
# Build/publish the vendored API
./gradlew -p pumpkin-api :api:publishToMavenLocal :gradle-plugin:publishToMavenLocal

# Translate and build the use-case component
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/uc1/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar examples/wasm/use-cases/uc1
./gradlew -p wasm-tests/uc1 build

# Run with a warm component cache
mkdir -p cache
./pumpkin
```
