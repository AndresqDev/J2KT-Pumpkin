# Player probe

A minimal external Minecraft client used to validate Pumpkin plugin player
events against a real server. It reuses Pumpkin's own protocol crate, so the
packet layout always matches the server build. This avoids third-party protocol
libraries, which do not ship Minecraft 26.4 (protocol 778) packet definitions.

The probe:

1. performs a full login/configuration/play handshake;
2. sends `!core` in chat;
3. runs a command as a player (default `/j2ktcore`, overridable);
4. prints any chat text containing the expected markers.

## Requirements

- A Pumpkin source checkout at `0.3.0+26.4-26.70`.
- Stable Rust.
- A running Pumpkin server built from the same tag.

## Install and build

```bash
./install.sh /path/to/Pumpkin
cd /path/to/Pumpkin
cargo build -p j2kt-external-bot
```

The install script copies the probe to `tools/j2kt-external-bot` and adds it to
the Pumpkin workspace member list. The first build compiles `pumpkin-data` and
takes several minutes.

## Run

Start the server with offline mode, no encryption, and compression disabled so
vanilla clients and probes share the simplest packet path:

```toml
[networking.java]
enabled = true
address = "127.0.0.1:25589"
online_mode = false
encryption = false
view_distance = 2
simulation_distance = 2

[networking.java.compression]
enabled = false

[plugins]
ask_permission_confirmation = false
verify_signatures = false
allow_unsigned = true
```

Then:

```bash
# Usage: j2kt-external-bot <address> [player-name] [command]
/path/to/Pumpkin/target/debug/j2kt-external-bot 127.0.0.1:25589 j2kt-tester j2ktcore
```

## Expected evidence

### Command-only probe

With a plugin that registers a command (no event listeners), the player command
path is fully green:

```text
[plugin] command-probe loading
[plugin] command-probe registered
Loaded j2kt-command-probe (1.0.0)
[plugin] command-probe invoked by j2kt-tester
Player (j2kt-tester): executed command /j2ktprobe
```

Probe output:

```text
joined
sending command /j2ktprobe
packet ... text: probe command ok for j2kt-tester
done
```

This proves player command dispatch, sender names, permissions, and
`sendMessage` to a player.

### Event probe

The join handler **body** runs (the join message is applied and the player
message is sent), but the store then traps while returning from the borrowed
`event` export. See
[`wasm-tests/event-probe`](../../wasm-tests/event-probe). The exact output is in
that probe's README. Commands, tasks, and later events from the same plugin stop
working after the trap.

### uc1

`j2kt-core-use-case` reaches `core use case loading in data`, applies
`Welcome j2kt-tester`, sends `Use /j2ktcore to test the plugin`, and then dies on
the event teardown. Its chat and command responses require a fix for the event
ABI bug.

## Notes

- The component cache warms the cold JIT load from about 124 s to about 182 ms.
  Do not use short startup timeouts on the first run.
- `mineflayer`/`minecraft-data` 1.68 and 3.120 know protocol 778 in their version
  metadata, but published packages still lack the 26.4 packet tables.
- On ARM64, Pumpkin 0.3.0 fails before plugin instantiation with
  `unable to make memory executable`; use an x86_64 host for this probe.
