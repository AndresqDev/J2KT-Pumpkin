#!/usr/bin/env python3
"""Generate Java-friendly Pumpkin event stubs from Pumpkin's v0.2 event.wit.

The v0.2 API exposes `event` as a resource whose getter returns an owned event
record.  Java cannot model owned resources ergonomically, so the stub keeps the
v0.1-friendly `Event.PlayerJoinEvent` / `Event.PlayerJoinEventData` shape while
the Kotlin compatibility layer translates it to the generated resource API.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

ROOT = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("pumpkin-api/wit/v0.2")
OUT = Path(sys.argv[2]) if len(sys.argv) > 2 else Path("pumpkin-stub/src/main/java/pumpkin")

text = (ROOT / "event.wit").read_text()
player_text = (ROOT / "player.wit").read_text()


def pascal(value: str) -> str:
    value = value.replace("%", "")
    return "".join(part[:1].upper() + part[1:] for part in value.split("-"))


def camel(value: str) -> str:
    value = value.replace("%", "")
    p = pascal(value)
    return p[:1].lower() + p[1:]


def snake(value: str) -> str:
    return value.replace("-", "_").upper()


def block(name: str, source: str = text) -> str:
    match = re.search(rf"{name}\s*\{{(.*?)\n    \}}", source, re.S)
    return match.group(1) if match else ""


def split_top(value: str) -> list[str]:
    parts, depth, current = [], 0, ""
    for ch in value:
        if ch == "<":
            depth += 1
        elif ch == ">":
            depth -= 1
        if ch == "," and depth == 0:
            parts.append(current.strip())
            current = ""
        else:
            current += ch
    if current.strip():
        parts.append(current.strip())
    return parts


def boxed(value: str) -> str:
    return {"boolean": "Boolean", "int": "Integer", "long": "Long", "float": "Float",
            "double": "Double", "char": "Character", "byte": "Byte", "short": "Short"}.get(value, value)


def java_type(wit: str) -> str:
    wit = wit.strip()
    if wit.startswith("list<"):
        return "java.util.List<" + boxed(java_type(wit[5:-1])) + ">"
    if wit.startswith("option<"):
        return boxed(java_type(wit[7:-1]))
    if wit.startswith("tuple<"):
        inner = split_top(wit[6:-1])
        if len(inner) == 3 and all(x.strip() in ("f64", "f32") for x in inner):
            return "Position"
        return "Object"
    base = {
        "string": "String", "bool": "boolean",
        "u8": "int", "u16": "int", "u32": "int", "u64": "long",
        "s8": "int", "s16": "int", "s32": "int", "s64": "long",
        "f32": "float", "f64": "double",
        "player": "Player", "%world": "World", "world": "World",
        "text-component": "TextComponent", "position": "Position",
        "block-pos": "BlockPos", "item-stack": "ItemStack",
        "uuid": "Uuid", "game-mode": "Common.GameMode",
        "hand": "Common.Hand", "click-type": "Object",
        "enchantment": "Object", "damage-type": "Object",
        "screen": "Object", "dialog": "Object",
        "java-minecraft-version": "JavaMinecraftVersion",
        "bedrock-minecraft-version": "BedrockMinecraftVersion",
        "java-connection-state": "JavaConnectionState",
        "target-reason": "TargetReason",
        "raw-packet": "RawPacket",
        "java-serverbound-packet": "Object", "java-clientbound-packet": "Object",
        "bedrock-serverbound-packet": "Object", "bedrock-clientbound-packet": "Object",
    }.get(wit)
    if base:
        return base
    if wit.endswith("-data") or wit.endswith("-event") or wit.endswith("-offer"):
        return "Object"
    return "Object"


# --- types -----------------------------------------------------------------

records: dict[str, list[tuple[str, str, str]]] = {}
for match in re.finditer(r"record ([\w-]+) \{(.*?)\n    \}", text, re.S):
    name = match.group(1)
    fields = []
    for line in match.group(2).splitlines():
        line = line.strip()
        if not line or line.startswith("///"):
            continue
        if ":" not in line:
            continue
        field, type_ = line.split(":", 1)
        type_ = type_.strip().rstrip(",")
        fields.append((camel(field.strip()), java_type(type_), type_))
    records[name] = fields

event_type_body = block("enum event-type")
event_types = [snake(x.strip().rstrip(",")) for x in event_type_body.splitlines()
               if x.strip() and not x.strip().startswith("///")]

priority_body = block("enum event-priority")
priorities = [snake(x.strip().rstrip(",")) for x in priority_body.splitlines()
              if x.strip() and not x.strip().startswith("///")]

# event resource getters -> record names
event_body = block("resource event")
getters = re.findall(r"get-([a-z0-9-]+):\s*func\(\)\s*->\s*result<([a-z0-9-]+)>;", event_body)
setters = set(re.findall(r"set-([a-z0-9-]+):\s*func\(", event_body))
assert len(getters) == len(event_types), (len(getters), len(event_types))
assert all(name in setters for name, _ in getters)

enum_sources = {
    "JavaMinecraftVersion": player_text,
    "BedrockMinecraftVersion": player_text,
    "JavaConnectionState": text,
    "TargetReason": text,
}
enum_values: dict[str, list[str]] = {}
for enum_name, source in enum_sources.items():
    body = block(f"enum {snake(enum_name).lower().replace('_', '-')}", source)
    if not body:
        # fall back to a case-insensitive scan
        m = re.search(r"enum\s+([a-z0-9-]+)\s*\{(.*?)\n    \}", source, re.S)
        body = ""
        for candidate in re.finditer(r"enum\s+([a-z0-9-]+)\s*\{(.*?)\n    \}", source, re.S):
            if candidate.group(1).replace("-", "") == enum_name.lower().replace("_", ""):
                body = candidate.group(2)
                break
    values = [snake(x.strip().rstrip(",")) for x in body.splitlines()
              if x.strip() and not x.strip().startswith("///")]
    enum_values[enum_name] = values

# --- Event.java ------------------------------------------------------------

lines = [
    "package pumpkin;",
    "",
    "import java.util.List;",
    "",
    "/**",
    " * Java-friendly mirror of Pumpkin's v0.2 event resource API.",
    " * Generated from event.wit; do not edit by hand.",
    " */",
    "public class Event {",
    "    public enum EventPriority { " + ", ".join(priorities) + " }",
    "    public enum EventType { " + ", ".join(event_types) + " }",
    "",
    "    public boolean isCancelled() { return false; }",
    "    public void setCancelled(boolean cancelled) {}",
    "",
]

# raw-packet and other non-event record types
for name, fields in records.items():
    if name.endswith("-event"):
        continue
    cls = pascal(name)
    lines.append(f"    public static class {cls} {{")
    for field, jtype, _ in fields:
        lines.append(f"        private {jtype} {field};")
    lines.append(f"        public {cls}() {{")
    lines.append("        }")
    lines.append(f"        public {cls}(" + ", ".join(f"{jtype} {field}" for field, jtype, _ in fields) + ") {")
    for field, _, _ in fields:
        lines.append(f"            this.{field} = {field};")
    lines.append("        }")
    for field, jtype, _ in fields:
        cap = field[:1].upper() + field[1:]
        prefix = "is" if jtype == "boolean" else "get"
        lines.append(f"        public {jtype} {prefix}{cap}() {{ return {field}; }}")
        lines.append(f"        public void set{cap}({jtype} value) {{ this.{field} = value; }}")
    lines.append("    }")
    lines.append("")

for name, fields in records.items():
    if not name.endswith("-event"):
        continue
    data_cls = pascal(name) + "Data"
    lines.append(f"    public static class {data_cls} {{")
    for field, jtype, _ in fields:
        lines.append(f"        private {jtype} {field};")
    lines.append(f"        public {data_cls}() {{")
    lines.append("        }")
    lines.append(f"        public {data_cls}(" + ", ".join(f"{jtype} {field}" for field, jtype, _ in fields) + ") {")
    for field, _, _ in fields:
        lines.append(f"            this.{field} = {field};")
    lines.append("        }")
    for field, jtype, _ in fields:
        cap = field[:1].upper() + field[1:]
        prefix = "is" if jtype == "boolean" else "get"
        lines.append(f"        public {jtype} {prefix}{cap}() {{ return {field}; }}")
        lines.append(f"        public void set{cap}({jtype} value) {{ this.{field} = value; }}")
    # v0.1 source compatibility for the changed player-command-send record.
    if name == "player-command-send-event":
        lines.append("        /** v0.1 compatibility: first command in the list, or an empty string. */")
        lines.append("        public String getCommand() { return commands == null || commands.isEmpty() ? \"\" : commands.get(0); }")
        lines.append("        /** v0.1 compatibility: replaces the command list with a single command. */")
        lines.append("        public void setCommand(String value) { this.commands = List.of(value == null ? \"\" : value); }")
    lines.append("    }")
    lines.append("")

for getter, record in getters:
    variant = pascal(record)
    data_cls = pascal(record) + "Data"
    lines.append(f"    public static final class {variant} extends Event {{")
    lines.append(f"        private final {data_cls} value;")
    lines.append(f"        public {variant}({data_cls} value) {{ this.value = value; }}")
    lines.append(f"        public {data_cls} getValue() {{ return value; }}")
    fields = records.get(record, [])
    for field, jtype, _ in fields:
        cap = field[:1].upper() + field[1:]
        prefix = "is" if jtype == "boolean" else "get"
        lines.append(f"        public {jtype} {prefix}{cap}() {{ return value.{prefix}{cap}(); }}")
        if field == "cancelled":
            lines.append(f"        @Override public void setCancelled(boolean value) {{ this.value.set{cap}(value); }}")
    if record == "player-command-send-event":
        lines.append("        /** v0.1 compatibility: first command in the list, or an empty string. */")
        lines.append("        public String getCommand() { return value.getCommand(); }")
        lines.append("        /** v0.1 compatibility: replaces the command list with a single command. */")
        lines.append("        public void setCommand(String value) { this.value.setCommand(value); }")
    lines.append("    }")
    lines.append("")

lines.append("}")
(OUT / "Event.java").write_text("\n".join(lines) + "\n")

# --- top-level enums -------------------------------------------------------

for enum_name, values in enum_values.items():
    (OUT / f"{enum_name}.java").write_text(
        "package pumpkin;\n\n"
        f"/** Generated from the Pumpkin v0.2 WIT {enum_name} enum. */\n"
        f"public enum {enum_name} {{ " + ", ".join(values) + " }\n"
    )

(OUT / "EventType.java").write_text(
    "package pumpkin;\n\n"
    "/** Event selector used by {@link EventRegistry#listen}. Generated from event.wit. */\n"
    "public enum EventType {\n" + ",\n".join(event_types) + "\n}\n"
)

print(f"generated {OUT / 'Event.java'} with {len(records)} records and {len(getters)} events")
