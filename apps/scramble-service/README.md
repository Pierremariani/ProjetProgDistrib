# scramble-service

Service Python (FastAPI) qui génère les mélanges des épreuves 2x2 à 5x5.

## Endpoints

| Méthode | Chemin | Description |
|---|---|---|
| `GET` | `/health` | Sonde de vie |
| `GET` | `/scramble?event=333` | Nouveau mélange (`222`, `333`, `444`, `555`) |
| `GET` | `/scramble/events` | Épreuves disponibles |
| `GET` | `/docs` | Documentation OpenAPI interactive |

Les mélanges sont générés par coups aléatoires (jamais deux fois la même
face, jamais trois coups sur le même axe).

## Développement local

```bash
python -m venv .venv
source .venv/bin/activate        # Windows : .venv\Scripts\Activate.ps1
python -m pip install -r requirements-dev.txt

uvicorn app.main:app --reload --port 8001
python -m pytest
ruff check . && ruff format --check .
```