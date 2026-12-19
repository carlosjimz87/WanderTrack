#!/usr/bin/env python3
"""Inventory production composables and trace them to Android Studio Preview hosts.

This is a source inventory, not a Kotlin compiler or a render test. It understands
this project's top-level Kotlin functions, direct calls and @Preview annotations.
Private functions are resolved in their own file before imports/global names.
Route hosts explicitly substitute the UI layer for effectful DI entry points.
"""
from __future__ import annotations

import argparse
from collections import deque
from dataclasses import dataclass
from pathlib import Path
import re
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[1]
SOURCE_ROOTS = ("app/src/main", "core/designsystem/src/main")
APP = "app/src/main/java/com/carlosjimz87/wandertrack/"
# These functions own DI, authentication or lifecycle effects. Their documented
# Preview hosts render the same UI layer with local inputs; they do not call the route.
ROUTE_HOSTS = {
    "navigation/AppNavigation.kt#AppNavigation": "AppNavigationPreview",
    "navigation/ScreenshotNavigation.kt#ScreenshotNavigation": "ScreenshotNavigationPreview",
    "ui/screens/auth/LoginScreen.kt#LoginScreen": "LoginScreenPreview",
    "ui/screens/auth/SignUpScreen.kt#SignUpScreen": "SignUpScreenPreview",
    "ui/screens/map/MapScreen.kt#MapScreen": "MapScreenPreview",
    "ui/screens/profile/ProfileScreen.kt#ProfileScreen": "ProfileScreenPreview",
    "ui/screens/splash/SplashScreen.kt#SplashScreen": "SplashScreenPreview",
}


def mask_literals(text: str) -> str:
    # Keep offsets and newlines, so line numbers still refer to the real source.
    pattern = r'"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|//[^\n]*|/\*[\s\S]*?\*/'
    return re.sub(pattern, lambda m: re.sub(r"[^\n]", " ", m.group()), text)


def matching(text: str, start: int, opening: str, closing: str) -> int:
    depth = 0
    for pos in range(start, len(text)):
        if text[pos] == opening:
            depth += 1
        elif text[pos] == closing:
            depth -= 1
            if depth == 0:
                return pos
    raise ValueError(f"Unbalanced {opening} at offset {start}")


def annotations_before(text: str, pos: int) -> set[str]:
    prefix = text[:pos].rstrip()
    result = set()
    while prefix:
        end = len(prefix)
        if prefix.endswith(")"):
            depth = 1
            end -= 1
            while depth:
                end -= 1
                depth += (prefix[end] == ")") - (prefix[end] == "(")
        match = re.search(r"@(\w+)\s*$", prefix[:end])
        if not match:
            break
        result.add(match.group(1))
        prefix = prefix[:match.start()].rstrip()
    return result


@dataclass
class Function:
    path: str
    name: str
    line: int
    preview: bool
    body: str

    @property
    def key(self) -> str:
        return f"{self.path}#{self.name}"

    @property
    def short_name(self) -> str:
        return self.name.rsplit(".", 1)[-1]


def functions(path: str, source: str) -> list[Function]:
    text = mask_literals(source)
    pattern = r"(?m)^@Composable\s+(?:(?:private|internal|public|protected|inline)\s+)*fun\s+([\w.]+)\s*\("
    result = []
    for match in re.finditer(pattern, text):
        end_signature = matching(text, match.end() - 1, "(", ")")
        body_start = re.search(r"[={]", text[end_signature + 1:])
        if not body_start:
            raise ValueError(f"No body for {path}#{match.group(1)}")
        start = end_signature + 1 + body_start.start()
        if text[start] == "{":
            end = matching(text, start, "{", "}") + 1
        else:
            # Current expression-bodied composables return a single colors(...) call.
            paren = text.index("(", start)
            end = matching(text, paren, "(", ")") + 1
        result.append(Function(
            path, match.group(1), source.count("\n", 0, match.start()) + 1,
            "Preview" in annotations_before(text, match.start()), text[start:end],
        ))
    # Fail closed if new declaration syntax would silently escape this inventory.
    declarations = len(re.findall(r"(?m)^@Composable\b", text))
    if declarations != len(result):
        raise ValueError(f"Unsupported composable declaration in {path}")
    return result


def inventory(ref: str | None) -> dict[str, Function]:
    if ref:
        paths = subprocess.check_output(
            ["git", "ls-tree", "-r", "--name-only", ref, "--", *SOURCE_ROOTS], cwd=ROOT, text=True
        ).splitlines()
        sources = ((p, subprocess.check_output(["git", "show", f"{ref}:{p}"], cwd=ROOT, text=True))
                   for p in paths if p.endswith(".kt"))
    else:
        sources = ((str(p.relative_to(ROOT)), p.read_text())
                   for root in SOURCE_ROOTS for p in sorted((ROOT / root).rglob("*.kt")))
    result = {}
    for path, source in sources:
        for function in functions(path, source):
            if function.key in result:
                raise ValueError(f"Overload needs an explicit inventory key: {function.key}")
            result[function.key] = function
    return result


def coverage(items: dict[str, Function]) -> dict[str, tuple[str, str]]:
    by_name: dict[str, list[Function]] = {}
    for function in items.values():
        by_name.setdefault(function.short_name, []).append(function)
    edges = {}
    for function in items.values():
        targets = set()
        for name in re.findall(r"\b(\w+)\s*(?:\(|\{)", function.body):
            candidates = by_name.get(name, [])
            local = [c for c in candidates if c.path == function.path]
            for target in local or candidates:
                if local or len(candidates) == 1:
                    targets.add(target.key)
        edges[function.key] = targets
    covered = {}
    # Prefer the nearest host, so the inventory points to the most useful preview.
    for preview in (f for f in items.values() if f.preview):
        queue = deque([(preview.key, [preview.short_name])])
        seen = set()
        while queue:
            key, chain = queue.popleft()
            if key in seen:
                continue
            seen.add(key)
            if not items[key].preview:
                trace = " → ".join(chain)
                previous = covered.get(key)
                def rank(host: Function, call_chain: str) -> tuple[int, bool, bool]:
                    return (call_chain.count(" → "), host.path != items[key].path,
                            items[key].short_name not in host.short_name)
                if previous is None or rank(preview, trace) < rank(items[previous[0]], previous[1]):
                    covered[key] = (preview.key, trace)
            queue.extend((target, chain + [items[target].short_name]) for target in sorted(edges[key]))
    for route, host in ROUTE_HOSTS.items():
        route_key = APP + route
        host_key = route_key.split("#")[0] + "#" + host
        if route_key in items and host_key in items and items[host_key].preview:
            covered[route_key] = (host_key, "UI host; route effects excluded")
    return covered


def report(items: dict[str, Function], covered: dict[str, tuple[str, str]]) -> str:
    lines = ["| Composable | Preview host | Association |", "| --- | --- | --- |"]
    for key, function in sorted(items.items()):
        if function.preview:
            continue
        label = f"`{function.name}` ({function.path}:{function.line})"
        if key in covered:
            host, trace = covered[key]
            target = items[host]
            lines.append(f"| {label} | `{target.name}` ({target.path}:{target.line}) | {trace} |")
        else:
            lines.append(f"| {label} | **MISSING** | |")
    return "\n".join(lines)


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--ref", help="Inventory a Git revision, without changing the worktree")
    parser.add_argument("--table", action="store_true", help="Print the composable-to-Preview table (Markdown)")
    args = parser.parse_args()
    items = inventory(args.ref)
    covered = coverage(items)
    production = {key for key, f in items.items() if not f.preview}
    missing = sorted(production - covered.keys())
    previews = sum(f.preview for f in items.values())
    print(f"{len(production)} production composables; {previews} Preview hosts; "
          f"{len(production) - len(missing)} covered; {len(missing)} missing")
    for key in missing:
        print(f"MISSING: {key}")
    if args.table:
        print(report(items, covered))
    return bool(missing)


if __name__ == "__main__":
    sys.exit(main())
