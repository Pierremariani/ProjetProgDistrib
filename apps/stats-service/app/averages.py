"""Statistiques de speedcubing selon les règles WCA.

Conventions des valeurs renvoyées (en millisecondes) :
- un entier positif : le temps ou la moyenne ;
- ``DNF`` (-1) : le résultat est un DNF ;
- ``None`` : pas assez de temps pour calculer la statistique.
"""

from __future__ import annotations

import math
from collections.abc import Sequence
from dataclasses import dataclass
from enum import StrEnum

DNF = -1
PLUS_TWO_MS = 2000


class Penalty(StrEnum):
    OK = "OK"
    PLUS_TWO = "+2"
    DNF = "DNF"


@dataclass(frozen=True)
class Solve:
    time_ms: int
    penalty: Penalty = Penalty.OK

    def effective_ms(self) -> float:
        """Temps retenu pour les calculs : +2 ajoute 2 s, un DNF vaut l'infini."""
        if self.penalty is Penalty.DNF:
            return math.inf
        if self.penalty is Penalty.PLUS_TWO:
            return self.time_ms + PLUS_TWO_MS
        return self.time_ms


def _to_result(value: float) -> int:
    """Convertit un temps interne (float, inf) en valeur d'API (int ms ou DNF)."""
    if math.isinf(value):
        return DNF
    return int(round(value))


def best(solves: Sequence[Solve]) -> int | None:
    """Meilleur temps de la session. DNF si tous les temps sont des DNF."""
    if not solves:
        return None
    return _to_result(min(s.effective_ms() for s in solves))


def worst(solves: Sequence[Solve]) -> int | None:
    """Pire temps de la session. DNF dès qu'il y a au moins un DNF."""
    if not solves:
        return None
    return _to_result(max(s.effective_ms() for s in solves))


def mean(solves: Sequence[Solve]) -> int | None:
    """Moyenne des temps valides (les DNF sont exclus, comme dans csTimer)."""
    valid = [s.effective_ms() for s in solves if s.penalty is not Penalty.DNF]
    if not valid:
        return None
    return _to_result(sum(valid) / len(valid))


def trimmed_count(size: int) -> int:
    """Nombre de temps retirés de chaque côté : 5 % arrondi au supérieur (1 pour ao5 et ao12)."""
    return math.ceil(size * 0.05)


def average_of(window: Sequence[Solve]) -> int:
    """Moyenne WCA d'une fenêtre : on retire les meilleurs et les pires temps.

    Si le nombre de DNF dépasse le nombre de temps retirés côté « pire »,
    la moyenne est un DNF.
    """
    size = len(window)
    if size < 3:
        raise ValueError("une moyenne WCA nécessite au moins 3 temps")
    trim = trimmed_count(size)
    times = sorted(s.effective_ms() for s in window)
    dnf_count = sum(1 for t in times if math.isinf(t))
    if dnf_count > trim:
        return DNF
    kept = times[trim : size - trim]
    return _to_result(sum(kept) / len(kept))


def current_average(solves: Sequence[Solve], n: int) -> int | None:
    """aoN courante : moyenne des N derniers temps."""
    if len(solves) < n:
        return None
    return average_of(solves[-n:])


def best_average(solves: Sequence[Solve], n: int) -> int | None:
    """Meilleure aoN glissante sur toute la session."""
    if len(solves) < n:
        return None
    results = [average_of(solves[i : i + n]) for i in range(len(solves) - n + 1)]
    valid = [r for r in results if r != DNF]
    return min(valid) if valid else DNF


def compute_stats(solves: Sequence[Solve]) -> dict[str, int | None]:
    """Toutes les statistiques d'une session, dans l'ordre chronologique des temps."""
    return {
        "count": len(solves),
        "dnf_count": sum(1 for s in solves if s.penalty is Penalty.DNF),
        "best_ms": best(solves),
        "worst_ms": worst(solves),
        "mean_ms": mean(solves),
        "ao5_ms": current_average(solves, 5),
        "ao12_ms": current_average(solves, 12),
        "best_ao5_ms": best_average(solves, 5),
        "best_ao12_ms": best_average(solves, 12),
    }