from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "UP"}


def test_stats_of_full_session():
    solves = [{"time_ms": 10000 + i * 1000, "penalty": "OK"} for i in range(12)]
    response = client.post("/stats", json={"solves": solves})
    assert response.status_code == 200
    body = response.json()
    assert body["count"] == 12
    assert body["best_ms"] == 10000
    assert body["ao5_ms"] == 19000
    assert body["ao12_ms"] == 15500


def test_stats_with_penalties():
    solves = [
        {"time_ms": 10000, "penalty": "OK"},
        {"time_ms": 10000, "penalty": "+2"},
        {"time_ms": 11000},
        {"time_ms": 13000, "penalty": "OK"},
        {"time_ms": 9000, "penalty": "DNF"},
    ]
    body = client.post("/stats", json={"solves": solves}).json()
    assert body["dnf_count"] == 1
    assert body["worst_ms"] == -1
    assert body["ao5_ms"] == 12000


def test_empty_session_returns_nulls():
    body = client.post("/stats", json={"solves": []}).json()
    assert body["count"] == 0
    assert body["best_ms"] is None
    assert body["ao5_ms"] is None


def test_rejects_negative_time():
    response = client.post("/stats", json={"solves": [{"time_ms": -5}]})
    assert response.status_code == 422


def test_rejects_unknown_penalty():
    response = client.post(
        "/stats", json={"solves": [{"time_ms": 1000, "penalty": "+4"}]}
    )
    assert response.status_code == 422
