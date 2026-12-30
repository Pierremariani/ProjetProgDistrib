"""Point d'entrée HTTP du scramble-service."""

from fastapi import FastAPI, HTTPException, Query
from pydantic import BaseModel

from app.scrambler import EVENTS, generate

app = FastAPI(
    title="CubeTimer scramble-service",
    version="0.1.0",
    description="Génération de mélanges pour les épreuves de speedcubing.",
)


class ScrambleResponse(BaseModel):
    event: str
    scramble: str


class EventResponse(BaseModel):
    id: str
    name: str
    length: int


@app.get("/health")
def health() -> dict[str, str]:
    """Sonde de vie utilisée par Docker Compose et Kubernetes."""
    return {"status": "UP"}


@app.get("/scramble", response_model=ScrambleResponse)
def scramble(event: str = Query(default="333", max_length=10)) -> ScrambleResponse:
    """Renvoie un nouveau mélange pour l'épreuve demandée."""
    if event not in EVENTS:
        raise HTTPException(status_code=400, detail=f"Épreuve inconnue : {event}")
    return ScrambleResponse(event=event, scramble=generate(event))


@app.get("/scramble/events", response_model=list[EventResponse])
def events() -> list[EventResponse]:
    """Liste des épreuves disponibles."""
    return [
        EventResponse(id=event_id, name=spec.name, length=spec.length)
        for event_id, spec in EVENTS.items()
    ]