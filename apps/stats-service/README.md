# stats-service

Service Python (FastAPI) qui calcule les statistiques d'une session de
speedcubing selon les règles WCA.

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/health` | Sonde de vie |
| `POST` | `/stats` | Calcule les statistiques d'une liste de temps |
| `GET` | `/docs` | Documentation OpenAPI interactive |

Exemple :

```bash
curl -X POST http://localhost:8000/stats \
  -H "Content-Type: application/json" \
  -d '{"solves":[{"time_ms":12000},{"time_ms":11000,"penalty":"+2"},{"time_ms":10000},{"time_ms":9000,"penalty":"DNF"},{"time_ms":13000}]}'
```

Valeurs renvoyées en millisecondes : `-1` = DNF, `null` = pas assez de temps.

## Développement local

```bash
python -m venv .venv
source .venv/bin/activate        # Windows : .venv\Scripts\Activate.ps1
python -m pip install -r requirements-dev.txt

uvicorn app.main:app --reload --port 8000
python -m pytest
ruff check . && ruff format --check .
```