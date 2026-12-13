# Version compatibility

## Supported matrix

| Component | Version |
|---|---|
| J2KT Pumpkin | 0.2.0 |
| Pumpkin Stub | 0.3.0 |
| Pumpkin Kotlin/Wasm API | 0.2.0 (vendored in `pumpkin-api/`) |
| Pumpkin plugin WIT | `pumpkin:plugin@0.2.0` at commit `6b55751` |
| Kotlin | 2.5.0 |
| Java | 21 |
| Gradle | 9.8.1 |

## Tested Pumpkin server

| Pumpkin | Channel | Result |
|---|---|---|
| `0.3.0+26.4-26.70` | release | Runtime gate for the v0.2 update |

The v0.2 WIT is the supported ABI for this release. Pumpkin 0.3.0 removed the
v0.1 plugin API.

## Async API 0.2

The Kotlin bindings are generated with the async Kotlin backend from
`Kotlin/wit-bindgen` PR #23 (commit `40c47bf`) plus a local `import:all`
blocking adapter. Every async host import is exposed to translated Java as a
normal synchronous method that blocks through Pumpkin's component async
runtime. Async exports remain asynchronous. This keeps Java plugin source
synchronous without using the host's synchronous canonical lowering.

The generated bindings are checked in under
`pumpkin-api/api/src/wasmWasiMain/generated/`. Regeneration requires
`WIT_BINDGEN_BIN` pointing at the patched generator.

## Kotlin version

Kotlin 2.5.0 is required. The generated bindings use Kotlin/Wasm internal
component-model APIs (`ComponentModelInternalApi`, `AsyncSupport`) that are not
stable across Kotlin major/minor versions. Kotlin 2.6+ requires regenerating and
validating the bindings.

## WASI

Pumpkin 0.3.0 hosts plugins with WASI Preview 3. The vendored component
pipeline uses a self-contained preview1 shim for the stock Kotlin/Wasm runtime.
The shim discards stdout/stderr, synthesizes clocks/randomness, and denies
filesystem/socket access. The plugin API itself does not depend on WASI.
A native Kotlin WASI p3 bridge is the next milestone for plugins that need real
files/stdout.

## Resource ownership

The generated Kotlin/Wasm wrappers consume resource handles passed to methods. A
`Player` or `TextComponent` passed to `BossBar.addPlayer` or `BossBar.setTitle`
must not be reused. Use `BossBar.removeAll()` to close a bar and create fresh
text components for each update.

Events are decoded from the host's v0.2 `event` resource. Blocking handlers
write the mutable record back; non-blocking handlers are read-only and the
decoded event resources are closed after dispatch.

## Command and permission registration

Commands must attach a handler ID before `context.registerCommand`. Permissions
must use the plugin metadata namespace, for example:

```text
tpsbar-java:command.toggle
```

## Known translator constraints

- A Java utility class with only a private no-argument constructor currently
  produces an ambiguous Kotlin constructor. Use an abstract utility class or a
  public constructor.
- Trivial getters and setters are folded into Kotlin properties that take the
  getter's visibility. A field with a getter but no matching setter keeps a
  restricted setter (`private set`), so it is declared in the class body instead
  of the primary constructor.
- A getter whose body is more than `return field;`, or that overrides or is
  overridden by another method, keeps its function form, and callers keep
  calling `getX()`. A subclass in another file that overrides a folded getter is
  not detected; the override must be adjusted by hand.
- Resolving which accessors became properties in another file requires the
  symbol solver (enabled by default). With `--no-symbols`, calls into other
  files fall back to the `getX()` → `x` naming convention.
