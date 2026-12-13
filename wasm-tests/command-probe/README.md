# Player command probe

Validates the player command path without registering any event listeners:

1. registers permission `j2kt-command-probe:use` with `PermissionDefault.ALLOW`;
2. registers the `j2ktprobe` command with that permission;
3. logs the sender name and sends a message back to the player.

With this probe the plugin store stays alive: no `handle-event` call is made.

## Build

```bash
# From the J2KT-Pumpkin repository root
java -jar build/libs/j2kt-pumpkin-0.2.0-all.jar \
  --out wasm-tests/command-probe/build/generated/kotlin \
  --classpath libs/pumpkin-stub.jar \
  wasm-tests/command-probe/src/main/java

./gradlew -p wasm-tests/command-probe build
```

The component is `wasm-tests/command-probe/build/command-probe.wasm`.

## Run

Start Pumpkin with offline mode, no encryption, and compression disabled. Copy
the component into `plugins/`, then use the player probe:

```bash
tools/player-probe/install.sh /path/to/Pumpkin
cargo build -p j2kt-external-bot
/path/to/Pumpkin/target/debug/j2kt-external-bot 127.0.0.1:25589 j2kt-tester j2ktprobe
```

## Expected output

Server:

```text
Auto-approving permissions for plugin "j2kt-command-probe"
[plugin] command-probe loading
[plugin] command-probe registered
Loaded j2kt-command-probe (1.0.0)
[plugin] command-probe invoked by j2kt-tester
Player (j2kt-tester): executed command /j2ktprobe
```

Client:

```text
joined
sending command /j2ktprobe
packet ... text: probe command ok for j2kt-tester
done
```

## Permission naming

The node must contain a colon:

```java
"j2kt-command-probe:use"
```

With `"j2kt-command-probe.use"` the host registers that node but builds the
command requirement as `j2kt-command-probe:j2kt-command-probe.use`, so the
player is denied while the console sender still works.
