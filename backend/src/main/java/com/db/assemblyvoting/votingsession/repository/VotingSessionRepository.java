package com.db.assemblyvoting.votingsession.repository;

import com.db.assemblyvoting.votingsession.enums.VotingSessionStatus;
import com.db.assemblyvoting.votingsession.model.VotingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface VotingSessionRepository extends JpaRepository<VotingSession, UUID> {

    boolean existsByAgendaId(UUID agendaId);

    boolean existsByAgendaIdAndStatus(UUID agendaId, VotingSessionStatus status);

    List<VotingSession> findAllByStatusAndEndsAtLessThanEqual(VotingSessionStatus status, Instant currentTime);

    Optional<VotingSession> findByIdAndAgendaId(UUID sessionId, UUID agendaId);

    List<VotingSession> findAllByAgendaIdOrderByCreatedAtDesc(UUID agendaId);

}