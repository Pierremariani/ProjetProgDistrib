"""Test d'intégration : solve-service appelle réellement stats-service.

Prérequis : la stack Docker Compose tourne (python scripts/project.py compose-up).
Les URL peuvent être changées avec SOLVE_URL et STATS_URL.
"""

import os
import time

import httpx
import pytest

SOLVE_URL = os.environ.get("SOLVE_URL", "http://localhost:8080")
STATS_URL = os.environ.get("STATS_URL", "http://localhost:8000")
STARTUP_TIMEOUT_S = 120


def wait_until_healthy(base_url: str) -> None:
    deadline = time.monotonic() + STARTUP_TIMEOUT_S
    while time.monotonic() < deadline:
        try:
            if httpx.get(f"{base_url}/health", timeout=2).status_code == 200:
                return
        except httpx.HTTPError:
            pass
        time.sleep(2)
    pytest.fail(f"{base_url} n'est pas devenu disponible en {STARTUP_TIMEOUT_S} s")


@pytest.fixture(scope="module", autouse=True)
def services_ready():
    wait_until_healthy(STATS_URL)
    wait_until_healthy(SOLVE_URL)


@pytest.fixture
def session_id():
    response = httpx.post(f"{SOLVE_URL}/sessions", json={"name": "integration"})
    assert response.status_code == 201
    sid = response.json()["id"]
    yield sid
    httpx.delete(f"{SOLVE_URL}/sessions/{sid}")


def test_both_services_are_healthy():
    assert httpx.get(f"{STATS_URL}/health").json() == {"status": "UP"}
    assert httpx.get(f"{SOLVE_URL}/health").json() == {"status": "UP"}


def test_session_stats_are_computed_by_stats_service(session_id):
    for time_ms in (10000, 11000, 12000, 13000, 20000):
        response = httpx.post(
            f"{SOLVE_URL}/sessions/{session_id}/solves",
            json={"timeMs": time_ms, "scramble": "R U R' U'"},
        )
        assert response.status_code == 201

    stats = httpx.get(f"{SOLVE_URL}/sessions/{session_id}/stats").json()

    assert stats["count"] == 5
    assert stats["best_ms"] == 10000
    assert stats["worst_ms"] == 20000
    assert stats["ao5_ms"] == 12000


def test_penalties_are_taken_into_account(session_id):
    ids = []
    for time_ms in (10000, 11000, 12000, 13000, 14000):
        body = httpx.post(
            f"{SOLVE_URL}/sessions/{session_id}/solves", json={"timeMs": time_ms}
        ).json()
        ids.append(body["id"])

    httpx.patch(f"{SOLVE_URL}/solves/{ids[0]}", json={"penalty": "DNF"})
    httpx.patch(f"{SOLVE_URL}/solves/{ids[1]}", json={"penalty": "DNF"})

    stats = httpx.get(f"{SOLVE_URL}/sessions/{session_id}/stats").json()

    assert stats["dnf_count"] == 2
    assert stats["ao5_ms"] == -1