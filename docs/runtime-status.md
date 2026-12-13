# Runtime status (experimental)

This branch updates the Java-to-Kotlin stack to Pumpkin's v0.2 WIT and Pumpkin
0.3.0. The build, translation, componentization, and static validation are green.
Live plugin execution is **not yet green** and is the remaining release gate.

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

## Open blocker

On the full use-case component, Pumpkin reaches plugin initialization but does
not log the plugin's first `Logging.log`/`Context.getDataFolder` call. The host
process stays at ~100% CPU. The same component compiles with `wasmtime compile`
in about 8 seconds, so this is not Wasmtime code generation.

The first host call is a synchronous WIT import (`context.get-data-folder` or
`logging.log`). The current bindings expose async imports through
`AsyncSupport.blockOnCurrent`; synchronous imports still use the canonical
synchronous lowering. The next debugging step is a one-call probe that calls
only an async import (for example `context.reload-commands-for-everyone`) and
then returns, followed by a probe that calls only a synchronous import.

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
