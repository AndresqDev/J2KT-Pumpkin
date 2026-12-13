#!/usr/bin/env python3
"""Generate the Java-facing PluginEvent wrappers and the v0.2 event codec."""
from __future__ import annotations

import re
import sys
from pathlib import Path

WIT = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("pumpkin-api/wit/v0.2/event.wit")
OUT = Path(sys.argv[2]) if len(sys.argv) > 2 else Path("pumpkin-compat/src/wasmWasiMain/kotlin/plugin")
text = WIT.read_text()

KOTLIN_KEYWORDS = {
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in",
    "interface", "is", "null", "object", "package", "return", "super", "this", "throw",
    "true", "try", "typealias", "typeof", "val", "var", "when", "while", "by", "catch",
    "constructor", "delegate", "dynamic", "field", "file", "finally", "get", "import",
    "init", "param", "property", "receiver", "set", "setparam", "where", "actual",
    "abstract", "annotation", "companion", "const", "crossinline", "data", "enum",
    "expect", "external", "final", "infix", "inline", "inner", "internal", "lateinit",
    "noinline", "open", "operator", "out", "override", "private", "protected", "public",
    "reified", "sealed", "suspend", "tailrec", "vararg", "value",
}


def pascal(value: str) -> str:
    value = value.replace("%", "")
    return "".join(part[:1].upper() + part[1:] for part in value.split("-"))


def camel(value: str) -> str:
    value = value.replace("%", "")
    p = pascal(value)
    return p[:1].lower() + p[1:]


def kid(value: str) -> str:
    return f"`{value}`" if value in KOTLIN_KEYWORDS else value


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


def resource_cleanup(expr: str, wit_type: str) -> list[str]:
    wit_type = wit_type.strip()
    if wit_type in ("player", "%world", "world", "text-component", "item-stack"):
        return [f"            {expr}.close()"]
    if wit_type.startswith("list<"):
        inner = wit_type[5:-1].strip()
        if inner in ("player", "%world", "world", "text-component", "item-stack"):
            return [f"            {expr}.forEach {{ it.close() }}"]
    if wit_type.startswith("option<"):
        inner = wit_type[7:-1].strip()
        if inner in ("player", "%world", "world", "text-component", "item-stack"):
            return [f"            {expr}?.close()"]
    return []


records: dict[str, list[tuple[str, str]]] = {}
for match in re.finditer(r"record ([\w-]+) \{(.*?)\n    \}", text, re.S):
    fields = []
    for line in match.group(2).splitlines():
        line = line.strip()
        if not line or line.startswith("///") or ":" not in line:
            continue
        field, type_ = line.split(":", 1)
        fields.append((camel(field.strip()), type_.strip().rstrip(",")))
    records[match.group(1)] = fields

event_body = re.search(r"resource event \{(.*?)\n    \}", text, re.S).group(1)
getters = re.findall(r"get-([a-z0-9-]+):\s*func\(\)\s*->\s*result<([a-z0-9-]+)>;", event_body)
setters = set(re.findall(r"set-([a-z0-9-]+):\s*func\(", event_body))
assert all(name in setters for name, _ in getters)

# --- PluginEvent.kt --------------------------------------------------------

lines = [
    "package plugin",
    "",
    "import pumpkin.Event",
    "",
    "/**",
    " * Java-compatible event wrapper over Pumpkin's v0.2 event resource.",
    " *",
    " * The generated v0.2 API exposes events as a borrowed resource. Java plugins",
    " * expect the v0.1-shaped mutable event objects, so this layer decodes the",
    " * resource, lets the listener mutate the record, and writes it back only for",
    " * blocking handlers.",
    " */",
    "sealed class PluginEvent {",
    "    internal abstract fun writeBack(event: Event.Event): Result<Unit>",
    "    internal open fun cleanup() {}",
    "    open var isCancelled: Boolean = false",
    "",
]

for getter, record in getters:
    wrapper = pascal(record)
    fields = records.get(record, [])
    lines.append(f"    class {wrapper}(val value: Event.{wrapper}) : PluginEvent() {{")
    for field, wit_type in fields:
        prop = kid(field)
        lines.append(f"        var {prop}")
        lines.append(f"            get() = value.{prop}")
        lines.append(f"            set(newValue) {{ value.{prop} = newValue }}")
    if record == "player-command-send-event":
        lines.append("        var command")
        lines.append("            get() = value.commands.firstOrNull() ?: \"\"")
        lines.append("            set(newValue) { value.commands = listOf(newValue) }")
    if any(field == "cancelled" for field, _ in fields):
        lines.append("        override var isCancelled: Boolean")
        lines.append("            get() = value.cancelled")
        lines.append("            set(newValue) { value.cancelled = newValue }")
    lines.append(f"        override fun writeBack(event: Event.Event): Result<Unit> = event.set{pascal(record[len('player-join-'):]) if False else pascal(record)}")
    # The setter name is derived from the record name, not the wrapper helper.
    setter_name = "set" + "".join(part.capitalize() for part in record.removesuffix("-event").split("-"))
    lines[-1] = f"        override fun writeBack(event: Event.Event): Result<Unit> = event.{setter_name}(value)"
    cleanup_lines = []
    for field, wit_type in fields:
        cleanup_lines += resource_cleanup(f"value.{kid(field)}", wit_type)
    if cleanup_lines:
        lines.append("        override fun cleanup() {")
        lines.extend(cleanup_lines)
        lines.append("        }")
    lines.append("    }")
    lines.append("")

lines.append("}")
(OUT / "PluginEvent.kt").write_text("\n".join(lines) + "\n")

# --- EventCodec.kt ---------------------------------------------------------

codec = [
    "package plugin",
    "",
    "/** Decodes a host event resource into the Java-compatible wrapper for its registered type. */",
    "internal object EventCodec {",
    "    fun decode(type: pumpkin.Event.EventType, event: pumpkin.Event.Event): PluginEvent? = when (type) {",
]

for getter, record in getters:
    wrapper = pascal(record)
    codec.append(
        f"        pumpkin.Event.EventType.{record.removesuffix('-event').replace('-', '_').upper()} -> "
        f"event.get{pascal(getter)}().getOrNull()?.let {{ PluginEvent.{wrapper}(it) }}"
    )
codec.append("    }")
codec.append("}")
(OUT / "EventCodec.kt").write_text("\n".join(codec) + "\n")

print(f"generated {OUT / 'PluginEvent.kt'} with {len(getters)} events")
