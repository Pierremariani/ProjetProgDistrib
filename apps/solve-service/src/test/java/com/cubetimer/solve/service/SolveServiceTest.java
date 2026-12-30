package com.cubetimer.solve.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

import com.cubetimer.solve.entity.Penalty;
import com.cubetimer.solve.entity.Session;
import com.cubetimer.solve.entity.Solve;

@DataJpaTest
@Import(SolveService.class)
class SolveServiceTest {

    @Autowired
    private SolveService service;

    @Test
    void createsAndListsSessions() {
        service.createSession("  3x3 principal ");
        service.createSession("OH");

        List<Session> sessions = service.listSessions();

        assertThat(sessions).extracting(Session::getName).containsExactly("3x3 principal", "OH");
    }

    @Test
    void addsSolveWithDefaults() {
        Session session = service.createSession("3x3");

        Solve solve = service.addSolve(session.getId(), 12345, null, null, "R U R' U'", null, null);

        assertThat(solve.getId()).isNotNull();
        assertThat(solve.getEvent()).isEqualTo("333");
        assertThat(solve.getPenalty()).isEqualTo(Penalty.OK);
        assertThat(solve.getSolvedAt()).isNotNull();
    }

    @Test
    void listsSolvesInChronologicalOrder() {
        Session session = service.createSession("3x3");
        Instant now = Instant.now();
        service.addSolve(session.getId(), 3000, Penalty.OK, "333", null, null, now);
        service.addSolve(session.getId(), 1000, Penalty.OK, "333", null, null, now.minusSeconds(60));
        service.addSolve(session.getId(), 2000, Penalty.OK, "333", null, null, now.minusSeconds(30));

        List<Solve> solves = service.listSolves(session.getId());

        assertThat(solves).extracting(Solve::getTimeMs).containsExactly(1000, 2000, 3000);
    }

    @Test
    void updatesPenaltyAndComputesEffectiveTime() {
        Session session = service.createSession("3x3");
        Solve solve = service.addSolve(session.getId(), 10000, Penalty.OK, "333", null, null, null);

        Solve updated = service.updatePenalty(solve.getId(), Penalty.PLUS_TWO);

        assertThat(updated.getPenalty()).isEqualTo(Penalty.PLUS_TWO);
        assertThat(updated.effectiveTimeMs()).isEqualTo(12000);
    }

    @Test
    void deletesSolve() {
        Session session = service.createSession("3x3");
        Solve solve = service.addSolve(session.getId(), 10000, Penalty.OK, "333", null, null, null);

        service.deleteSolve(solve.getId());

        assertThat(service.listSolves(session.getId())).isEmpty();
    }

    @Test
    void deletesSessionWithItsSolves() {
        Session session = service.createSession("3x3");
        service.addSolve(session.getId(), 10000, Penalty.OK, "333", null, null, null);

        service.deleteSession(session.getId());

        assertThat(service.listSessions()).isEmpty();
    }

    @Test
    void unknownSessionThrowsNotFound() {
        assertThatThrownBy(() -> service.listSolves(999L)).isInstanceOf(NotFoundException.class);
    }

    @Test
    void unknownSolveThrowsNotFound() {
        assertThatThrownBy(() -> service.updatePenalty(999L, Penalty.DNF))
                .isInstanceOf(NotFoundException.class);
    }
}
