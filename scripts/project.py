#!/usr/bin/env python3
"""Commandes portables du projet CubeTimer (Linux, macOS, Windows).

Usage :
    python scripts/project.py verify        # tests + lint de tous les services
    python scripts/project.py test-python   # tests des services Python
    python scripts/project.py test-java     # tests + checkstyle du solve-service
    python scripts/project.py compose-up    # construit et démarre la stack Docker Compose
    python scripts/project.py integration   # test d'intégration entre services
    python scripts/project.py compose-down  # arrête la stack
"""

from __future__ import annotations

import os
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
PYTHON_SERVICES = ["stats-service", "scramble-service"]
IS_WINDOWS = os.name == "nt"


def run(command: list[str], cwd: Path = ROOT) -> None:
    print(f"\n$ {' '.join(command)}  (dans {cwd.relative_to(ROOT) or '.'})", flush=True)
    result = subprocess.run(command, cwd=cwd, check=False)
    if result.returncode != 0:
        sys.exit(result.returncode)


def test_python() -> None:
    for service in PYTHON_SERVICES:
        path = ROOT / "apps" / service
        if not path.exists():
            continue
        run([sys.executable, "-m", "ruff", "check", "."], cwd=path)
        run([sys.executable, "-m", "ruff", "format", "--check", "."], cwd=path)
        run([sys.executable, "-m", "pytest"], cwd=path)


def test_java() -> None:
    path = ROOT / "apps" / "solve-service"
    gradlew = str(path / ("gradlew.bat" if IS_WINDOWS else "gradlew"))
    run([gradlew, "test", "checkstyleMain", "checkstyleTest"], cwd=path)


def verify() -> None:
    test_python()
    test_java()


def compose_up() -> None:
    run(["docker", "compose", "up", "--build", "--detach", "--wait"])
    run(["docker", "compose", "ps"])


def compose_down() -> None:
    run(["docker", "compose", "down", "--volumes"])


def integration() -> None:
    run([sys.executable, "-m", "pytest", "-v", "tests/integration"])


COMMANDS = {
    "verify": verify,
    "test-python": test_python,
    "test-java": test_java,
    "compose-up": compose_up,
    "compose-down": compose_down,
    "integration": integration,
}


def main() -> None:
    if len(sys.argv) != 2 or sys.argv[1] not in COMMANDS:
        print(__doc__)
        sys.exit(1)
    COMMANDS[sys.argv[1]]()


if __name__ == "__main__":
    main()