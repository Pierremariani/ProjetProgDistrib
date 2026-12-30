"""Point d'entrée HTTP du stats-service."""

from fastapi import FastAPI
from pydantic import BaseModel, Field

from app.averages import Penalty, Solve, compute_stats

app = FastAPI(
    title="CubeTimer stats-service",
    version="0.1.1",
    description="Calcul des statistiques de speedcubing selon les règles WCA.",
)


class SolveIn(BaseModel):
    time_ms: int = Field(ge=0, le=24 * 3600 * 1000, description="Temps brut en millisecondes")
    penalty: Penalty = Field(default=Penalty.OK, description="OK, +2 ou DNF")


class StatsRequest(BaseModel):
    solves: list[SolveIn] = Field(
        default_factory=list,
        max_length=100_000,
        description="Temps de la session, du plus ancien au plus récent",
    )


class StatsResponse(BaseModel):
    """Valeurs en ms ; -1 signifie DNF ; null signifie « pas assez de temps »."""

    count: int
    dnf_count: int
    best_ms: int | None
    worst_ms: int | None
    mean_ms: int | None
    ao5_ms: int | None
    ao12_ms: int | None
    best_ao5_ms: int | None
    best_ao12_ms: int | None


class SolveIn(BaseModel):
    time_ms: int = Field(ge=0, le=24 * 3600 * 1000, description="Temps brut en millisecondes")
    penalty: Penalty = Field(default=Penalty.OK, description="OK, +2 ou DNF")


class StatsRequest(BaseModel):
    solves: list[SolveIn] = Field(
        default_factory=list,
        max_length=100_000,
        description="Temps de la session, du plus ancien au plus récent",
    )


class StatsResponse(BaseModel):
    """Valeurs en ms ; -1 signifie DNF ; null signifie « pas assez de temps »."""

    count: int
    dnf_count: int
    best_ms: int | None
    worst_ms: int | None
    mean_ms: int | None
    ao5_ms: int | None
    ao12_ms: int | None
    best_ao5_ms: int | None
    best_ao12_ms: int | None


@app.get("/health")
def health() -> dict[str, str]:
    """Sonde de vie utilisée par Docker Compose et Kubernetes."""
    return {"status": "UP"}


@app.post("/stats", response_model=StatsResponse)
def stats(request: StatsRequest) -> StatsResponse:
    """Calcule best, worst, mean, ao5, ao12 et meilleures moyennes d'une session."""
    solves = [Solve(s.time_ms, s.penalty) for s in request.solves]
    return StatsResponse(**compute_stats(solves))


@app.post("/stats", response_model=StatsResponse)
def stats(request: StatsRequest) -> StatsResponse:
    """Calcule best, worst, mean, ao5, ao12 et meilleures moyennes d'une session."""
    solves = [Solve(s.time_ms, s.penalty) for s in request.solves]
    return StatsResponse(**compute_stats(solves))


@app.post("/stats", response_model=StatsResponse)
def stats(request: StatsRequest) -> StatsResponse:
    """Calcule best, worst, mean, ao5, ao12 et meilleures moyennes d'une session."""
    solves = [Solve(s.time_ms, s.penalty) for s in request.solves]
    return StatsResponse(**compute_stats(solves))