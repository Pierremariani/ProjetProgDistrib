"""Point d'entrée HTTP du stats-service."""

from fastapi import FastAPI

app = FastAPI(
    title="CubeTimer stats-service",
    version="0.1.0",
    description="Calcul des statistiques de speedcubing selon les règles WCA.",
)


@app.get("/health")
def health() -> dict[str, str]:
    """Sonde de vie utilisée par Docker Compose et Kubernetes."""
    return {"status": "UP"}
