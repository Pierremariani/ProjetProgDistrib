import pytest

from app.averages import (
    DNF,
    Penalty,
    Solve,
    average_of,
    best,
    best_average,
    compute_stats,
    current_average,
    mean,
    trimmed_count,
    worst,
)


def ok(ms: int) -> Solve:
    return Solve(ms)


def plus2(ms: int) -> Solve:
    return Solve(ms, Penalty.PLUS_TWO)


def dnf(ms: int = 10000) -> Solve:
    return Solve(ms, Penalty.DNF)


class TestEffectiveTime:
    def test_plus_two_adds_two_seconds(self):
        assert plus2(10000).effective_ms() == 12000

    def test_dnf_is_infinite(self):
        assert dnf().effective_ms() == float("inf")


class TestBestWorstMean:
    def test_empty_session(self):
        assert best([]) is None
        assert worst([]) is None
        assert mean([]) is None

    def test_best_and_worst(self):
        solves = [ok(12000), ok(9000), plus2(8000)]
        assert best(solves) == 9000
        assert worst(solves) == 12000

    def test_best_ignores_dnf_but_worst_is_dnf(self):
        solves = [ok(12000), dnf()]
        assert best(solves) == 12000
        assert worst(solves) == DNF

    def test_best_is_dnf_when_all_dnf(self):
        assert best([dnf(), dnf()]) == DNF

    def test_mean_excludes_dnf(self):
        assert mean([ok(10000), ok(20000), dnf()]) == 15000

    def test_mean_none_when_only_dnf(self):
        assert mean([dnf()]) is None


class TestTrimmedCount:
    @pytest.mark.parametrize(("size", "expected"), [(5, 1), (12, 1), (50, 3), (100, 5)])
    def test_five_percent_rounded_up(self, size, expected):
        assert trimmed_count(size) == expected


class TestAverageOf:
    def test_ao5_removes_best_and_worst(self):
        window = [ok(10000), ok(11000), ok(12000), ok(13000), ok(20000)]
        assert average_of(window) == 12000

    def test_ao5_with_one_dnf_counts_as_worst(self):
        window = [ok(10000), ok(11000), ok(12000), ok(13000), dnf()]
        assert average_of(window) == 12000

    def test_ao5_with_two_dnf_is_dnf(self):
        window = [ok(10000), ok(11000), ok(12000), dnf(), dnf()]
        assert average_of(window) == DNF

    def test_ao5_applies_plus_two(self):
        window = [ok(10000), plus2(10000), ok(11000), ok(13000), ok(9000)]
        # temps effectifs : 9000, 10000, 11000, 12000, 13000 -> on garde 10000, 11000, 12000
        assert average_of(window) == 11000

    def test_average_is_rounded_to_millisecond(self):
        window = [ok(10000), ok(10001), ok(10001), ok(10002), ok(10003)]
        # (10001 + 10001 + 10002) / 3 = 10001.33
        assert average_of(window) == 10001

    def test_ao12_with_one_dnf(self):
        window = [ok(10000 + i * 100) for i in range(11)] + [dnf()]
        # on retire 10000 et le DNF, moyenne de 10100..11000
        assert average_of(window) == 10550

    def test_too_small_window(self):
        with pytest.raises(ValueError):
            average_of([ok(1), ok(2)])


class TestCurrentAndBestAverage:
    def test_not_enough_solves(self):
        solves = [ok(10000)] * 4
        assert current_average(solves, 5) is None
        assert best_average(solves, 5) is None

    def test_current_average_uses_last_solves(self):
        solves = [ok(50000)] * 5 + [ok(10000)] * 5
        assert current_average(solves, 5) == 10000

    def test_best_average_finds_best_window(self):
        solves = [ok(20000)] * 5 + [ok(10000)] * 5 + [ok(30000)] * 5
        assert best_average(solves, 5) == 10000

    def test_best_average_is_dnf_when_every_window_is_dnf(self):
        solves = [dnf()] * 6
        assert best_average(solves, 5) == DNF


class TestComputeStats:
    def test_full_session(self):
        solves = [ok(10000 + i * 1000) for i in range(12)]
        stats = compute_stats(solves)
        assert stats["count"] == 12
        assert stats["dnf_count"] == 0
        assert stats["best_ms"] == 10000
        assert stats["worst_ms"] == 21000
        assert stats["mean_ms"] == 15500
        assert stats["ao5_ms"] == 19000
        assert stats["ao12_ms"] == 15500
        assert stats["best_ao5_ms"] == 12000
        assert stats["best_ao12_ms"] == 15500

    def test_empty_session(self):
        stats = compute_stats([])
        assert stats["count"] == 0
        assert stats["ao5_ms"] is None
        assert stats["best_ms"] is None
