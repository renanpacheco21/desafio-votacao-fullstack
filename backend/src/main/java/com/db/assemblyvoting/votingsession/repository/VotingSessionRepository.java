package com.db.assemblyvoting.votingsession.repository;

import com.db.assemblyvoting.votingsession.model.VotingSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VotingSessionRepository extends JpaRepository<VotingSession, UUID> {

    boolean existsByAgendaId(UUID agendaId);

}