#!/usr/bin/env python3
"""Capture bounded Android diagnostics on Linux and macOS GitHub runners."""

import subprocess
import sys
from pathlib import Path


def capture(output_dir: Path, filename: str, command: list[str]) -> None:
    output_dir.mkdir(parents=True, exist_ok=True)
    path = output_dir / filename
    try:
        with path.open("w", encoding="utf-8") as output:
            subprocess.run(
                command,
                stdout=output,
                stderr=subprocess.STDOUT,
                check=False,
                timeout=20,
            )
    except FileNotFoundError as error:
        path.write_text(f"Diagnostic command unavailable: {error}\n", encoding="utf-8")
    except OSError as error:
        path.write_text(f"Diagnostic command failed to execute: {error}\n", encoding="utf-8")
    except subprocess.TimeoutExpired:
        with path.open("a", encoding="utf-8") as output:
            output.write("Diagnostic command timed out after 20 seconds.\n")


def main() -> None:
    output_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else Path(".")
    capture(output_dir, "android-logcat.txt", ["adb", "logcat", "-d"])
    capture(output_dir, "package-service.txt", ["adb", "shell", "dumpsys", "package"])


if __name__ == "__main__":
    main()
