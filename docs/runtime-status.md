# Runtime status (experimental)

This branch updates the Java-to-Kotlin stack to Pumpkin's v0.2 WIT and Pumpkin
0.3.0. The build, translation, componentization, and static validation are green.
Live execution of the full use-case plugin is **not yet green** and is the
remaining release gate.

## Verified

- `pumpkin-api` 0.2.0 compiles and publishes to Maven Local with Kotlin 2.5.0.
- `pumpkin-stub` 0.3.0 builds; it contains 285 event variants and the v0.2 event
  record fields.
- J2KT translates the five use-case examples and five packet examples with zero
  translation errors.
- Both Wasm projects compile and assemble components; `wasm-tools validate`
  passes. The generated component imports `pumpkin:plugin@0.2.0` and no WASI
  Preview 1/2 interfaces.
- On Pumpkin `0.3.0+26.4-26.70` x86_64, a minimal translated component with an
  empty `onLoad` loads and reports its metadata (`Loaded j2kt-minimal (1)`).
- Probe A: an `onLoad` that calls only the async import
  `context.reloadCommandsForEveryone()` loads.
- Probe B: an `onLoad` that calls only the synchronous `Logging.log` loads.
- Probe C: an `onLoad` that calls the synchronous `context.getDataFolder()` and
  logs its return value loads (`J2KT folder probe: data`).
- Probe D: a plugin that extends `PumpkinCompatPlugin` with an empty `onLoad`
  loads.
- Probe E: the same compat plugin with a non-empty metadata permission list
  loads, auto-approves the permission, and reaches `onLoad`.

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

## Remaining blocker

The full `CoreUseCasePlugin` component still does not reach its first log line.
The plugin process remains alive but does not log `core use case loading...`, even
after the three probes above pass. The next isolation target is the
`PumpkinCompatPlugin` base class and the first statements of the full `onLoad`
(resource constructors for `Permission`/`Command`, `context.registerPermission`,
`context.getServer`).

The full component is also much larger than the probes (about 1.1 MB versus
100 KB), so the next run should distinguish JIT/component load time from guest
execution. `wasmtime compile` succeeds on the full component in about 8 seconds.

## ARM64 host note

The Oracle ARM64 VPS can build and publish the whole stack, but Pumpkin's ARM64
binary fails to load even the minimal component with:

```text
Failed to load plugin as component: unable to make memory executable
```

The identical minimal component loads on x86_64, and `wasmtime compile` succeeds
on ARM64. This points at the ARM64 Pumpkin host/Wasmtime executable environment
rather than the generated component. Runtime validation should use an x86_64
Pumpkin host until that host-side issue is resolved.

## Commands used

```bash
# Build/publish the vendored API
./gradlew -p pumpkin-api :api:publishToMavenLocal :gradle-plugin:publishToMavenLocal

# Translate and build the use-case component
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/uc1/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar examples/wasm/use-cases/uc1
./gradlew -p wasm-tests/uc1 build

# Inspect the component
wasm-tools component wit wasm-tests/uc1/build/uc1.wasm
```
