# Vendored binding generator patch

The checked-in bindings under `api/src/wasmWasiMain/generated/` were produced by
the Kotlin/wit-bindgen async backend from PR #23 at commit `40c47bf`, with the
local patch in `wit-bindgen-j2kt.patch`.

The patch adds:

- `import:all` support for the async filter (so imports are exposed as blocking
  Java-friendly functions while exports stay async).
- `AsyncSupport.blockOnCurrent` for host imports called from an active async
  export task.
- Async canonical lowering for WIT `async` imports that are exposed to Java as
  synchronous functions.
- `HeapMemoryAllocator` for synchronous import adapters instead of the nested
  `ScopedMemoryAllocator`.

To regenerate:

```bash
git clone https://github.com/Snowiiii/wit-bindgen.git
cd wit-bindgen
git checkout 40c47bfc450244a379fd4afd494419962c956d04
git apply /path/to/j2kt-pumpkin/pumpkin-api/tools/wit-bindgen-j2kt.patch
cargo build --release -p wit-bindgen-cli
WIT_BINDGEN_BIN="$PWD/target/release/wit-bindgen" \
  ./gradlew -p pumpkin-api :api:generateWitBindings
```

Normal plugin and API builds do not need Rust; the generated sources are
checked in.
