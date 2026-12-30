"""Génération de mélanges par coups aléatoires (random-move).

Règles appliquées, comme dans les générateurs classiques :
- jamais deux fois la même face d'affilée (pas de « R R' ») ;
- jamais trois coups consécutifs sur le même axe (pas de « R L R »).

Remarque : les mélanges officiels WCA sont « random-state » (état aléatoire
puis résolution). Un mélange random-move suffisamment long est largement
suffisant pour l'entraînement.
"""

from __future__ import annotations

import random
from dataclasses import dataclass

MODIFIERS = ("", "'", "2")

# Axe de chaque face : faces opposées sur le même axe
AXES = {"U": 0, "D": 0, "R": 1, "L": 1, "F": 2, "B": 2}


@dataclass(frozen=True)
class EventSpec:
    name: str
    faces: tuple[str, ...]
    length: int


EVENTS: dict[str, EventSpec] = {
    "222": EventSpec("2x2x2", ("R", "U", "F"), 10),
    "333": EventSpec("3x3x3", ("U", "D", "R", "L", "F", "B"), 20),
    "444": EventSpec(
        "4x4x4",
        ("U", "D", "R", "L", "F", "B", "Uw", "Rw", "Fw"),
        40,
    ),
    "555": EventSpec(
        "5x5x5",
        ("U", "D", "R", "L", "F", "B", "Uw", "Dw", "Rw", "Lw", "Fw", "Bw"),
        60,
    ),
}


def axis_of(face: str) -> int:
    return AXES[face[0]]


def generate(event: str = "333", rng: random.Random | None = None) -> str:
    """Renvoie un mélange sous forme de texte, ex. « R U2 F' ... »."""
    if event not in EVENTS:
        raise ValueError(f"épreuve inconnue : {event}")
    spec = EVENTS[event]
    rng = rng or random.SystemRandom()

    moves: list[str] = []
    faces: list[str] = []
    while len(moves) < spec.length:
        face = rng.choice(spec.faces)
        if faces and face == faces[-1]:
            continue
        if (
            len(faces) >= 2
            and axis_of(face) == axis_of(faces[-1])
            and axis_of(faces[-1]) == axis_of(faces[-2])
        ):
            continue
        faces.append(face)
        moves.append(face + rng.choice(MODIFIERS))
    return " ".join(moves)