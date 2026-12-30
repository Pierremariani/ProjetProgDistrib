from fastapi.testclient import TestClient

from app.main import app

client = TestClient(app)


def test_health():
    response = client.get("/health")
    assert response.status_code == 200
    assert response.json() == {"status": "UP"}


def test_default_event_is_333():
    body = client.get("/scramble").json()
    assert body["event"] == "333"
    assert len(body["scramble"].split()) == 20


def test_scramble_for_given_event():
    body = client.get("/scramble", params={"event": "222"}).json()
    assert body["event"] == "222"
    assert len(body["scramble"].split()) == 10


def test_two_calls_give_different_scrambles():
    first = client.get("/scramble").json()["scramble"]
    second = client.get("/scramble").json()["scramble"]
    assert first != second


def test_unknown_event_returns_400():
    response = client.get("/scramble", params={"event": "999"})
    assert response.status_code == 400


def test_lists_events():
    body = client.get("/scramble/events").json()
    assert {e["id"] for e in body} == {"222", "333", "444", "555"}