import random

import pytest

from app.scrambler import EVENTS, axis_of, generate


@pytest.mark.parametrize("event", list(EVENTS))
def test_length_matches_event(event):
    moves = generate(event, random.Random(42)).split()
    assert len(moves) == EVENTS[event].length


@pytest.mark.parametrize("event", list(EVENTS))
def test_only_allowed_faces_and_modifiers(event):
    allowed = set(EVENTS[event].faces)
    for move in generate(event, random.Random(1)).split():
        face = move.rstrip("'2")
        assert face in allowed
        assert move[len(face) :] in ("", "'", "2")


@pytest.mark.parametrize("seed", range(50))
def test_never_same_face_twice_in_a_row(seed):
    faces = [m.rstrip("'2") for m in generate("333", random.Random(seed)).split()]
    assert all(a != b for a, b in zip(faces, faces[1:], strict=False))


@pytest.mark.parametrize("seed", range(50))
def test_never_three_moves_on_same_axis(seed):
    faces = [m.rstrip("'2") for m in generate("333", random.Random(seed)).split()]
    for a, b, c in zip(faces, faces[1:], faces[2:], strict=False):
        assert not (axis_of(a) == axis_of(b) == axis_of(c))


def test_same_seed_gives_same_scramble():
    assert generate("333", random.Random(7)) == generate("333", random.Random(7))


def test_unknown_event_is_rejected():
    with pytest.raises(ValueError):
        generate("999")