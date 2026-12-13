# Testing Java to Kotlin to Wasm

The repository contains two Wasm integration projects:

- `wasm-tests/uc1`: five API use cases.
- `wasm-tests/packets`: five packet examples.

Each project compiles translated Java against the vendored Pumpkin API `0.2.0` and the Pumpkin Gradle plugin `0.2.0`, using Kotlin 2.5.0 and WIT `pumpkin:plugin@0.2.0`.

## Run

```bash
./scripts/test-wasm.sh
```

The script publishes the vendored `pumpkin-api` to Maven Local when the `0.2.0` artifacts are not present. Set `PUMPKIN_API_KT_DIR` only to override the vendored checkout.

It then:

1. Builds the translator and uses the bundled stub JAR.
2. Translates the Java examples to Kotlin.
3. Builds both Kotlin/Wasm projects.
4. Validates the resulting components with the Pumpkin Gradle plugin.

Artifacts:

```text
wasm-tests/uc1/build/uc1.wasm
wasm-tests/packets/build/packets.wasm
```

## Coverage

| Area | Project |
|---|---|
| Lifecycle, metadata, logging | Core |
| Permissions, commands, suggestions | Core |
| Events, cancellation, unregister | Core / Moderation |
| Tasks and cancellation | Core / Moderation |
| IPC and AI goals | Core / Moderation |
| Text, player, server, world | Core / World |
| Inventory, GUI, forms, dialogs | Inventory |
| Scoreboard and teams | World |
| Blocks, entities, mobs, display entities | World |
| Recipes, datapacks, enchantments | Content |
| Boss bars | Runtime validation in TPSBar Java |
| WASI preview1 shim | Component load and Kotlin/Wasm runtime |
| Java and Bedrock packets | Packets |
| Data folder path | Core |

World generation is outside the project scope.

## Limits

The suite validates translation, Kotlin compilation, WIT component generation, and Wasm validation. Runtime behavior is tested against Pumpkin `0.3.0+26.4-26.70` with the vendored component pipeline. The generated components import `pumpkin:plugin@0.2.0` and no WASI Preview 1/2 interfaces; the bundled shim keeps the stock Kotlin/Wasm runtime self-contained on Pumpkin's WASI Preview 3 host.
